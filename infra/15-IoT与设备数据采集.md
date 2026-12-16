# 📖 15 · IoT 与设备数据采集

> 🧭 **阅读顺序 15 / 16（扩展篇）** ｜ ⬅️ [[14-系统生命周期全景]] ｜ ➡️ [[16-先进设计目录]]

> **本篇定位**：扩展篇，不占 00~14 主序列。「用 SPMS 学纪律、用 infra 学工程」的分工见 [[07-技术TODO]] 的学习载体分工节。本篇用开源制造管理系统 **SPMS-Server**（Java 17 + Spring Boot 3 单体，克隆在 `~/Desktop/learn/podman/SPMS-Server`）拆设备数据链路：它有一条完整的上报、校验去重、时序存储、健康检查链路，而且**带着一个启动即断的真实 bug**，是最好的教学样本。infra 侧路径根是 `~/Desktop/work/infra`。

## 🎯 要点

1. **IoT 的第一道分水岭不是协议，是数据方向**：设备侧「推」（MQTT 上报）vs 平台侧「拉」（轮询采集）。SPMS 是推，infra 是拉——因为一个是**数据面**（直面设备），一个是**管理面**（只管平台，设备协议全部外部化）。
2. **推模型的税是连接生命周期管理**：订阅必须常驻、断线必须重连、静默失效必须有显式信号。SPMS 三条全没做到，MQTT 订阅**启动即断**（§五，字节码实锤）；它的「沉默即故障」健康检查反而是全项目最值得抄的设计。
3. **拉模型的税是延迟与空转**，换来的是天然自愈：每次轮询都是新请求，失败下轮重来，没有「连接悄悄死了」这类问题。infra 用 150+ xxl-job（分布式定时任务平台）任务和双调度器付这笔税。
4. **两边都用 InfluxDB（时序数据库）存时序，但 infra 正在迁 VictoriaMetrics，且写失败有 Kafka（消息队列）兜底不丢数据**；SPMS 写失败直接丢弃。时序写入的可靠性设计，infra 高一个段位。

> **标注约定**（全套文档统一）：
> 🎯 一句话结论 · 🔑 必须理解的机制 · 📌 项目事实 · ⚠️ 机制易误判点 · ✅ 最佳实践规范

---

## 一、先建立直觉：两个世界

```
数据面（SPMS 工厂车间）                    管理面（infra 基础设施平台）
┌────────┐  MQTT publish   ┌────────┐     ┌────────────┐  HTTP 拉结果  ┌──────────┐
│ 设备    │ ──────────────▶ │ broker │     │ Eagle 采集器 │ ◀────────── │ infra     │
│ PLC/网关│                 │        │     │ (SNMP 采集)  │             │ device-   │
└────────┘                 └───┬────┘     └────────────┘             │ assets    │
                               │ subscribe                            └──────────┘
                           ┌───▼────┐      ┌────────────┐  Kafka 指标流 ┌──────────┐
                           │ SPMS   │      │ Luban 监控   │ ──────────▶ │ userate   │
                           │ 后端    │      └────────────┘             └──────────┘
                           └────────┘      ┌────────────┐  xxl-job 同步 ┌──────────┐
  设备主动推，后端被动收                      │ Odin/EP 平台 │ ──────────▶ │ tree/资产 │
  协议直面：MQTT                            └────────────┘             └──────────┘
                                            平台主动拉，设备协议在外部系统
```

🔑 **为什么 infra 不直连设备？** 不是技术缺失，是**职责边界**：SNMP（网络设备采集协议）采集由 Eagle 平台做、机器全量由 Odin 管、监控指标由 Luban 产、资产台账由 EP 维护——infra 是这些平台之上的「管理面」，只拉结果做比对、工单、告警、成本运营。制造系统（SPMS）没有这些外部平台可依赖，必须自己直面 MQTT。

📌 实测：infra 全仓 `MQTT|SNMP 协议栈|JSch|sshd` 0 命中；唯一 snmp 字样是外部采集器的 HTTP URL（`S-device-assets-service/.../config/DdCloudAsyncConfig.java:26`）。`S-agent-client-service` 名字像遥测（远程测量采集）agent，实际是**机器登录/命令授权**客户端（对接 Odin/Sven），不采数据。

⚠️ 易误判：看到「设备资产服务」就以为里面有采集协议栈。判断一个系统是不是数据面，看它**有没有协议客户端依赖**（Paho/SNMP4J/Modbus4J），而不是看业务名词。

---

## 二、MQTT 最小知识集（零基础从这里开始）

MQTT 是为「弱网、低功耗、海量设备」设计的轻量发布/订阅协议，跑在 TCP 上。五个概念就够读懂 SPMS：

| 概念 | 一句话 | 对比 Kafka |
|---|---|---|
| **broker** | 中转站（如 EMQX/Mosquitto），设备和服务端都只连它，互相不直连 | Kafka 也是 broker，但角色不同（见下） |
| **topic** | 消息的「频道名」，如 `sys/msg/v1`；订阅按 topic 过滤 | 类似，但 MQTT topic 是层级通配（`sys/#`） |
| **publish / subscribe** | 设备 publish，服务端 subscribe；**broker 主动推给订阅者** | 🔑 Kafka 是**消费者主动拉**（poll），MQTT 是 **broker 推**——这一字之差决定了两边的失败模式完全不同 |
| **QoS 0/1/2** | 投递保证：至多一次 / 至少一次 / 恰好一次（握手代价递增） | Kafka 靠 offset+幂等生产者自己保证 |
| **keepalive / 遗嘱** | 心跳保活；设备异常掉线时 broker 代发「遗嘱消息」通知其他人 | Kafka 无此概念（消费者组 rebalance 近似） |

🔑 **为什么设备侧偏爱 MQTT 而不是 HTTP/Kafka？**
1. 设备躲在路由器内网（NAT）和防火墙后面，**出站 TCP 长连接**天然穿透，不需要设备有公网地址；
2. 报文头最小 2 字节，弱网友好；
3. 双向：服务端也能往设备的订阅 topic 推「配置下发/指令」，HTTP 做不到（只能设备轮询）；
4. 遗嘱机制让「设备掉线」本身成为一条可订阅的消息。

⚠️ 但长连接是双刃剑：**连接会静默死亡**（网络抖动、broker 重启、客户端 bug），而「订阅者以为自己还在听」是推模型最危险的失效模式——§五整个案例都在讲这件事。

✅ 规范：任何 MQTT 订阅端必须三件套——**客户端常驻（不随方法栈销毁）、自动重连（或 connectionLost 里重建订阅）、静默失效的显式信号（健康检查/心跳计数）**。

---

## 三、SPMS 上行链路逐段拆（设备到存储）

📌 源码根：`SPMS-Server/src/main/java/cn/hamm/spms/module/iot/`。全链路：

```
设备/网关 ──publish──▶ broker topic: sys/msg/v1
                          │ subscribe（ReportEventListener 注册，ReportMqCallback 处理）
                          ▼
        ① JSON 解析 ReportData { deviceId, payloads:[{code,value}] }
        ② deviceId 即设备 uuid → 查 DeviceEntity，不存在直接丢弃（log）
        ③ 逐参数循环（每个参数独立 try-catch，坏一个不影响整批）：
             value 为 null → 跳过
             Redis 去重：key = iot:device:{uuid}:code:{code}，TTL 5s，值未变 → 跳过
             参数注册表校验：ParameterService.getByCode(code)，未注册 → 跳过
        ④ 写 InfluxDB：measurement = iot:device:{参数code}，tag = uuid，field = value
        ⑤ 系统参数回写 MySQL：Status→device.status / Alarm→device.alarm / PartCnt→device.partCount
        ⑥ 最新上报快照写 Redis：iot:device:{uuid}:report:（前端「实时数据」读这里，不查时序库）
        ⑦ 更新 AtomicLong lastReportAt（健康检查的数据源，§五）
```

🔑 三个值得学的设计：

1. **冷热分离**：历史曲线查 InfluxDB，实时值查 Redis 快照，设备状态查 MySQL——三种查询三种存储，谁也不拖累谁。这和 [[11-数据存储与分层]] 的「七类存储职责边界」是同一个思想在不同项目的投影。
2. **短期去重防抖**：设备按 `rate`（采集频率，`@Min(200)` 毫秒）周期上报，值没变就不写时序库。⚠️ 注意注释原话：这个 5 秒过期（TTL）的去重 key「**不要当持久数据读**」——它只是写路径的防抖，不是缓存。
3. **单参数异常隔离**：一个坏参数（类型错、未注册）只跳过自己，不拖垮整批上报。infra 的采集任务同款设计（`ServerIpUplinkInterfaceServiceImpl.java:223-242` 单批隔离 + 告警）。✅ 规范：批量处理里，单条失败必须隔离 + 显式记录，这是两个项目共同验证过的纪律。

📌 参数模型：`ParameterEntity`（code/label 全局唯一，dataType 数值/非数值，isSystem 标记系统参数且 `@ReadOnly` 禁改）。**measurement（InfluxDB 的表）按参数分、设备靠 tag（索引标签）区分**——同一参数所有设备的数据落在一个 measurement 里，跨设备对比查询天然高效。

---

## 四、下行与读侧（服务端下发设备、前端读取）

| 接口 | 权限 | 设计点 |
|---|---|---|
| `getDeviceConfig` | `@Permission(login=false)` **免登录** | 设备拿 uuid 换采集配置；🔑 **只下发 code+label 最小集**，不下发参数全量元数据——免登录接口的数据最小化 |
| `getCurrentReport` | `authorize=false` | 读 Redis 最新快照，毫秒级 |
| `getDevicePayloadHistory` | `authorize=false` | 查 InfluxDB 历史曲线 |

📌 读侧工程细节（`common/influx/InfluxHelper.java`，316 行）：
- 客户端 **volatile + 双重检查锁**懒加载（线程安全地首次使用才创建；配置可热更，客户端跟着重建）；
- **escapeFlux 转义**：uuid/code 拼进 Flux（InfluxDB 的查询语言）前转义引号反斜杠——⚠️ 注入面不只 SQL 有，**每种查询语言都有**（对照 [[12-设计模式、最佳实践与设计缺陷]] §4.8 的 `${}` SQL 注入面，同族问题）；
- 数值型参数用 `aggregateWindow(mean, fill)` 按颗粒度聚合；非数值用 `limit(500)` 防全量拉取；
- 时间边界用带时区的标准格式（RFC3339）格式化，防时区歧义。

⚠️ 免登录加上 uuid 即凭证，带来**可枚举风险**：uuid 一旦泄露就能读该设备数据。SPMS 聊天室那边做了恒定时间密码比较防时序攻击，设备这边却没有速率限制——安全细节不一致，见 [[16-先进设计目录]] §4.2。

---

## 五、🔴 教学案例：订阅启动即断（推模型的税，一次交齐）

📌 **现象**：SPMS 的 IoT 上报链路在当前代码下**收不到任何消息**。三层原因叠加（均已核实，框架层用 Maven Central 的 airpower-mqtt 9.0.0 jar 反编译验证）：

```java
// ① ReportEventListener.listen() —— try-with-resources 包住了 MqttClient
try (MqttClient client = MqttHelper.createClient()) {
    client.subscribe("sys/msg/v1", callback);
}   // ← 方法返回即 close()：刚订阅就断开！

// ② MqttHelper.createClient()（9.0.0 字节码）—— 每次调用 new MqttClient(...)，无缓存
//    所以 try-with-resources 关掉的是唯一那条连接，没有「别人还持有」的可能

// ③ ReportMqCallback.connectionLost() —— 只 log + 计数，没有重连/重建订阅
```

🔑 **为什么这是推模型的经典事故**：拉模型（infra 轮询）里「连接」是每次请求新建的，死了下轮重来；推模型里「订阅」是**常驻状态**，它的生命周期必须和应用一样长。把常驻资源放进方法级 try-with-resources，等于把「订阅」当成了「一次请求」。

**怎么发现它？** SPMS 自己装了信号——`ReportHealthIndicator`（Spring Boot 自带健康检查端点 `/actuator/health` 的 `report` 组件）：

```java
long silenceSeconds = Configs.getAppConfig().getIotReportSilenceSeconds(); // app.iot-report-silence-seconds
if (silenceSeconds <= 0) return UP;          // 0 = 关闭检查
silentMillis > silenceMillis ? DOWN : UP     // 距上次收到消息超过阈值 → DOWN
```

✅ **这就是「沉默即故障」**：订阅断开不会抛异常、不会重试、日志里只有一行 connectionLost——如果没有这个健康检查，故障是**完全静默**的。把「多久没收到数据」本身当成健康信号，是推模型监控的标准答案。（infra 的对应物：轮询任务的 `delay_out_time_counter` 埋点 + 任务日志，拉模型的失效天然显式，所以它不需要这个设计。）

**怎么修**（✅ 规范）：

```java
// 1. 客户端常驻：去掉 try-with-resources，字段持有，@PreDestroy 时才 close
// 2. 自动重连：
MqttConnectOptions opts = new MqttConnectOptions();
opts.setAutomaticReconnect(true);            // Paho 内置指数退避重连
opts.setCleanSession(false);                 // 重连后恢复订阅（QoS>0 时 broker 补发）
// 3. 兜底：connectionLost 里若 automaticReconnect 不可用，手动重建 client + 重新 subscribe
// 4. 重连成功后补订阅（automaticReconnect 只恢复连接，不恢复订阅——cleanSession=true 时）
```

⚠️ 第 4 点是最容易漏的：Paho（MQTT 的 Java 客户端库）的 `automaticReconnect` **只重连不重订阅**（除非 cleanSession=false 且 broker 保留了会话）。很多人修到第 2 步就以为好了。

📌 同款反模式在 airpower-websocket 的 MQTT 模式里也存在（v5.x 源码 `startMqttListener` 同样 try-with-resources）；REDIS 模式的 WebSocket 不受此 bug 影响。**框架级 bug 会传染所有使用方**——这是「自研框架无公开源码 tag」的代价（SPMS 的 9.0.0 框架只能靠 jar 反编译核实行为）。

![[mqtt-annotated.png]]

交互版 [[mqtt-annotated.html]]；三个类的关键行与白话批注都在图里，修复四步见上文。

---

## 六、infra 的答案：不碰设备，五路拉取

📌 infra 的「采集」全部是**拉外部平台的结果**（路径均已源码核实）：

| # | 路径 | 干什么 | 调度 | 源码 |
|---|---|---|---|---|
| 1 | **HTTP 拉 Eagle**（SNMP 采集器） | 服务器上联交换机端口：拉结果、比对差异、批量写 MySQL | xxl-job，批量 1000，单批异常隔离 | `S-device-assets-service/.../ServerIpUplinkInterfaceServiceImpl.java:156-166`、入口 `ServerUplinkInterfaceJobTaskHandler.java:17-30` |
| 2 | **Odin 全量同步** | 服务树节点/机器全量拉取对齐 | xxl-job | `S-tree-service/.../SyncOdinAllMachineScheduler.java:27` |
| 3 | **EP 资产平台同步** | 按 tagNumber 比对后新增/更新/报废；**责任人/地址被外部擅改会告警** | xxl-job | `S-it-asset-base-service/.../ItAssetServiceImpl.java:128-180`、`AssetSyncHandler.java:19-44` |
| 4 | **Kafka 指标流消费** | Luban 监控指标驱动利用率重算；也从 InfluxDB 拉物理机 cpu/gpu | 消费者 | `S-userate-service/.../UseRateTaskKafkaConsumer.java:29-65`、`UseRateMetricIdcServiceImpl.java:118` |
| 5 | **Dubbo（内部 RPC 框架）跨服务拉** | 拓扑 BFF（给前端做聚合的层）、设备查询 | 请求触发 | `S-net-console-service/.../ICidrGatewayImpl.java` |

📌 调度规模：`@JobHandler` 150+、`@Scheduled` 约 40、另有 local-task-starter 高频任务（Redis 锁防多实例重复跑，机制与坑见你的笔记《服务端逻辑链-定时任务链路》：锁的过期时间设成任务间隔，任务一超时就会并发）。

**存储与可靠性**（对照 [[11-数据存储与分层]] 流 B）：
- 时序：从 InfluxDB（旧）迁往 **VictoriaMetrics**（新，用 PromQL 即 Prometheus 查询语言做 5 分钟聚合），迁移期双轨（`S-userate-producer-service/.../UsageDataKeeperServiceImpl.java:84-118`）；
- 🔑 **写失败不丢数据**：VM 写异常就告警，并把 **line-protocol（时序库的文本写入格式）原文送进 Kafka 重试队列**（`:72-80`）。对比 SPMS 写 InfluxDB 失败只 warn + 丢弃——同是时序写入，可靠性差一个段位。✅ 规范：时序写失败要有兜底队列（Kafka/本地表），原文可重放；这和 [[12-设计模式、最佳实践与设计缺陷]] §3.6 审计「Kafka 主 + MySQL 兜底」是同族思想（主路径求快、兜底求不丢）。
- 告警：阈值经 Nacos（配置中心）`@RefreshScope` 热更（`UseRateConfig` cpu/mem 低负载门槛），再走低负载流水线：扫描、生成、上报、分摊，按连续天数分桶；告警走**告警矩阵**（DC IM 机器人/邮件/短信/钉钉，`S-message-channel-starter`）。SPMS 的健康检查 DOWN 了**没有任何人被通知**——信号有了，通道没接。
- 最接近「设备探测」的模块：dns-order 的 **GTM（全局流量调度）健康探测**（探测 DNS 地址而非硬件，`GTMXXLScheduler.java:38` + 4 张探测/告警 mapper）。

---

## 七、推 vs 拉：选型判据

| 判据 | 推（MQTT/SPMS） | 拉（轮询/infra） |
|---|---|---|
| 延迟 | 秒级/亚秒 | 轮询间隔（5s~分钟） |
| 数据源数量 | 海量设备各自上报，broker 扛连接 | 少量平台 API，批量拉 |
| 网络方向 | 设备出站连接即可（NAT 友好） | 平台必须能访问数据源 API |
| 协议归属 | 自己直面协议栈（税：连接生命周期） | 外部化给采集平台（税：依赖外部可用性） |
| 失败模式 | **静默**（订阅死了没人知道），必须装显式信号 | **显式**（任务失败有日志/告警），下轮自愈 |
| 空转成本 | 无数据不耗资源 | 没变化也要扫（infra 的 `getLoopTaskOrders` 全表扫就是这笔税） |
| 重放/补数 | 靠 QoS/持久会话，弱 | 天然可重跑（改个时间窗再拉一遍） |

🔑 **判据一句话**：数据面（直面设备、秒级、海量源）用推；管理面（对接平台、分钟级、少量源）用拉。**混合形态**最常见：Eagle 用 SNMP 推采设备，infra 用 HTTP 拉 Eagle——「推转拉」的转换层把协议复杂度挡在了管理面之外。

✅ 规范：选推就必须预算「连接三件套 + 沉默健康检查 + 写失败兜底」的工程量；选拉就必须预算「分布式锁/租约 + 扫描窗口 + 空转成本」。SPMS 选了推但没付税（§五），infra 选了拉但锁 TTL 有坑——**没有免费的模型**。

---

## 八、SPMS 最大的空白：IoT × MES 没有打通

📌 MES（制造执行系统，管订单与报工）侧实测三个事实：
1. 设备上报的 `PartCnt`（实时产量）只回写 `DeviceEntity.partCount` **供展示**；
2. 订单报工 `addOrderDetail` 的唯一调用方是 `OrderController` 的**手工 HTTP 接口**；
3. `@EnableScheduling` 开着，但全仓 **0 个 `@Scheduled`**（AGENTS.md 描述的 `common/cron/` 目录不存在）。

🎯 也就是说：README 宣传的「设备数据驱动生产」目前是**断链**的——产量数据到了 MySQL 就停了，没有流向订单。

**怎么接上**（把 infra 的异步韧性抄过来）：

```
方案 A（事件驱动）：ReportMqCallback 里 PartCnt 变化 → 查该设备绑定的进行中订单
   → 调 addOrderDetail 自动报工（同事务，复用 SPMS 行锁纪律）
   ⚠️ 需要设备↔订单绑定关系（当前 DeviceEntity 没有订单引用，要加）
   ⚠️ 上报频率 ≠ 报工频率：按增量/阈值触发，不能每条上报都报工

方案 B（轮询对账，infra 模式）：第一个 @Scheduled 任务，周期扫设备产量快照
   → 与订单已报工量对账 → 差额生成报工 → 失败回滚状态 + 告警，下轮自愈
   ✅ 可观测、可重跑、天然幂等（对账差额为 0 即跳过）
```

🔑 方案 B 就是 infra「DB status 当队列 + 轮询推进 + 软失败自愈」的缩小版；如果报工要跨服务/异步化，再上 [[10-指标上报链路]] 的 outbox（同库消息表加轮询投递）与租约 CAS（带过期时间的锁，靠比较并交换来抢占）。**先对账、后事件**是稳妥顺序：对账兜底保证最终一致，事件驱动降低延迟。

---

## 九、动手：用 podman 跑一条 IoT 链路（含复现 bug）

> 目标：**先复现「订阅启动即断」，再修好它**——这比直接跑通更有学习价值。

```bash
# ① 起 broker 和时序库（本地实验，免认证仅限本机）
podman run -d --name mqtt -p 1883:1883 docker.io/library/eclipse-mosquitto:2 \
  mosquitto -c /mosquitto-no-auth.conf
podman run -d --name influx -p 8086:8086 docker.io/library/influxdb:2.7
# 1883/8086 是 MQTT/InfluxDB 的默认端口；密码/token 本地自拟，须与下面 SPMS 配置一致
podman exec influx influx setup --org spms --bucket spms \
  --username admin --password <自拟本地密码> --token <自拟本地token> --force

# ② SPMS 配置（application-production.yml）
#   airpower.mqtt: 指向本机 broker（默认端口 1883，user/pass 留空）
#   app.influxdb: 指向本机 InfluxDB（默认端口 8086），token/org/bucket 与①的 setup 一致
#   app.iot-report-silence-seconds: 30

# ③ 起 SPMS（需本地 MySQL 8 + Redis，ddl-auto=validate 要先建表），
#    管理端创建设备（记下 uuid）+ 注册参数（code=Temperature，dataType=数值）

# ④ 复现 bug：发一条上报
podman exec mqtt mosquitto_pub -t 'sys/msg/v1' \
  -m '{"deviceId":"<设备uuid>","payloads":[{"code":"Temperature","value":"36.5"}]}'
#    预期：SPMS 日志【没有】"数据上报"；30s 后 /actuator/health 的 report 组件 DOWN
#    broker 侧确认消息确实发出了：podman exec mqtt mosquitto_sub -t 'sys/msg/v1' -C 1（另开终端再 pub）

# ⑤ 修复（§五）：ReportEventListener 去掉 try-with-resources + setAutomaticReconnect(true)
#    重启后再 pub → 日志出现"数据上报" → health UP →
#    Redis: GET spms:iot:device:<uuid>:report:  / InfluxDB UI 查 measurement iot:device:Temperature
```

⚠️ 两个实验注意：去重 key 5 秒过期——**连发两条相同 value 第二条会被跳过**，这是设计不是 bug，验证时改个值；健康检查阈值设 0 会恒 UP，复现实验别设 0。

---

## 相关笔记

- [[00-总览与学习地图]] · [[10-指标上报链路]] · [[11-数据存储与分层]] · [[12-设计模式、最佳实践与设计缺陷]] · [[16-先进设计目录]]
- 外部：`~/Desktop/learn/podman/SPMS模块拆解与Infra对照.md`（完整对照报告）· `~/Desktop/learn/podman/服务端逻辑链-定时任务链路.md`（infra 轮询机制与锁坑）