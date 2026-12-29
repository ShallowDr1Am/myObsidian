	# 🧭 07 · infra 架构解析：L0~L8 九层

> ⬅️ [[06-启动与部署]] ｜ ➡️ [[08-日志治理]] ｜ ⭐必学机制 ✅✅本仓规范 📖认得即可

**这份是什么**：infra 仓库的分层架构解析。每层讲"这一层是什么、由哪些部件组成、它们怎么接起来"，配图按"先流程后代码"排。问答、动手、过关标准不在这里，留给复习篇。
**当前进度**：L0–L8 已读；L★ 待读。会不会做看 [[后端框架技能树TODO]]。
**SPMS 分工**：`~/Desktop/learn/podman/SPMS-Server`（320 文件干净样本）学规范写法——状态机、WebSocket、IoT 这三块 infra 里没有或太乱；回 infra 看大厂在压力下怎么变形。

---

## L0 · 认路：项目结构与模块分类

**41 个服务，三类，靠 packaging + 有无 `@SpringBootApplication` 区分**：pom 聚合是父工程（11 个）、无注解是库、有注解是可启动（42 个）。裸 main 不算——S-Core 有 6 个调试 main 仍是库。

**分层不看 `<modules>`**（那是平铺聚合），看依赖图：Entity → Dao → Core → starter → 业务服务。

**哪些值得看**：T1 停更≥12 月 12 个跳过、T2 半年~一年 5 个放低、T3 活跃 24 个值得看。名单在 [[02-模块地图]]§七。

**"老"≠"可以跳过"**：`S-userate-service` 只提交 4 次却是指标链主角——数据链路建好就不动了。判死要三信号交叉：git 最后提交 >18 月、表里最大时间戳 >1 年、无 Dubbo 消费者。三个都指向"死"才跳。

---

## L1 · 入口：一个服务怎么起来

以 `S-acl-service` 为样本（全项目最简：53 个 Java 文件、3 张表、1 个数据源）。

**入口 20 行拆开是三件套 + 两开关 + 一个 exclude**：

![[acl-annotated.png]]

*入口批注 · 交互版 [[acl-annotated.html]]*

- **三件套**：`@SpringBootConfiguration`（这是个配置类）+ `@EnableAutoConfiguration`（按条件装 Bean）+ `@ComponentScan`（扫包）。
- **两开关**：`@EnableDiscoveryClient` 把「应用」注册到 Nacos（HTTP 用）；`@EnableDubbo(scanBasePackages)` 扫 `@DubboService/@DubboReference`、起 Dubbo 容器、把「接口 provider」注册到 Nacos（RPC 用）。同一注册中心，两种东西。
- **exclude 官方数据源自动配置**：自研 starter 也走 spring.factories 建 Druid 池，两边抢建、顺序不保证；官方先跑会拿空的 `spring.datasource` 建错池。exclude 让自研的独占。

**配置文件只有端口和应用名，DB 地址在 Nacos；jar 只打自己，依赖外置**：

![[aclcfg-annotated.png]]

*配置批注 · 交互版 [[aclcfg-annotated.html]]*

**启动顺序**：拉配置（bootstrap）→ 建 Bean（主容器）→ Dubbo 暴露注册（主容器收尾，**不是独立阶段**）。52 秒动画 [[acl-startup-flow.html]]；细节在 [[05-服务是怎么启动的]]。

---

## L★ · 跟一条工单走 ⬜

**dgw 的 `POST /domain/apply`，12 步三个阶段**：同步提交 ①–⑧ 一次 HTTP 做完 → 定时任务每 15 秒接管 ⑨–⑪ → 倚天回调 ⑫。

![[gongdan-chain.png]]

*12 步时序 · 交互版 [[gongdan-chain.html]]*

| 步   | 做什么              | 靠谁                          |
| --- | ---------------- | --------------------------- |
| ①   | POST 进来          | dgw                         |
| ②   | 取操作人             | S-user-starter 读 username 头 |
| ③   | 参数校验             | 手写 if-else                  |
| ④   | 预检查：机房/端口/DSI    | 查 3 张表                      |
| ⑤   | 防重复提交            | 查 DB 该域名有无未完工单（不是 Redis）    |
| ⑥   | 起流程              | S-yt-starter → 倚天           |
| ⑦   | 写 3 张工单表         | 同一事务                        |
| ⑧   | 返回，工单进 operating | —                           |
| ⑨   | 扫 operating      | 定时任务，单实例锁                   |
| ⑩   | 问 LVS 结果         | 外部 mock:8833                |
| ⑪   | 回写 suc/fail      | 并推倚天节点                      |
| ⑫   | 倚天回调推下一节点        | ⚠️ 无鉴权、缺 break              |

**状态机**：

![[gongdan-state.png]]

*状态流转 · 交互版 [[gongdan-state.html]]*

**三处缺陷**：防重靠查表、并发两人同时提交会漏；回调无鉴权（内网信任）；`TASK_AGREE` 分支缺 `break` 会穿透。

**代码批注**——⭐ 只标架构亮点（三表写靠编程式事务 ⑤–⑧），取操作人/手写校验/查表防重是业务妥协、灰显认得即可：

![[gdapply-annotated.png]]

![[gdpoll-annotated.png]]

![[gdcallback-annotated.png]]

![[newold-annotated.png]]

*refactor-lab 干净版在 [[12-设计模式、最佳实践与设计缺陷]]§5.1。*

---

## L2 · 自动装配 —— 全项目的地基 ⭐⭐⭐

![[starter-design.png]]

*starter 全景：三泳道（作者 / Spring / 使用者）× 三阶段（构建期打包 → 启动期扫清单 → 条件+实例化）。交互版 [[starter-design.html]]*

**一个 starter = spring.factories 清单 + @Configuration + 若干 @Bean + 条件注解**。启动时 `SpringFactoriesLoader` 扫所有 jar 的清单，按 `EnableAutoConfiguration` key 收集类名，解析成 BeanDefinition 再实例化。

**装配链分两期**：构建期把清单打进 jar，启动期才读清单、按条件决定装不装：

![[autoconfig-sequence.png]]

*装配链 · 交互版 [[autoconfig-sequence.html]]*

**2026 最干净样板 S-melos**（接口 → 实现 → 构造器注入 → 单测）：

![[melos-annotated.png]]

*样板批注 · 交互版 [[melos-annotated.html]]*


**两个条件注解**：`@ConditionalOnBean`＝已有某 Bean 才装；`@ConditionalOnMissingBean`＝没有才装、用户自定义则退让。没它们会双份/冲突/缺配置硬装。

---

## L4 · RPC —— Dubbo ⭐⭐⭐

### 4.1 四件套：提供方 / 消费方 / 契约 / starter

![[dubbo.png]]

*四件套批注 · [[dubbo-annotated.html]]*

- **提供方** `@DubboService`：启动时把「接口名 + 本机地址」注册到 Nacos。
- **消费方** `@DubboReference`：只依赖接口，实现在另一进程、编译期拿不到，靠代理。
- **契约** `S-DubboApi`：独立 jar（接口 + DTO），双方共享、实现不共享。
- **starter** `S-dubbo-starter`：锁 Dubbo 版本、接 Nacos 注册、装三个 Filter。
- **`check=false`**：启动不校验提供方就绪，解启动顺序耦合。

**一次远程调用**：代理 → Filter 链 → 序列化 → Nacos 选址 → Netty → 提供方 Filter 链 → 反射调真方法 → 回传：

![[dubbo-rpc-sequence.png]]

*调用链时序 · [[dubbo-rpc-sequence.html]]*

### 4.2 Dubbo SPI ⭐

`META-INF/dubbo/接口全名` 文件，一行一个 `名字=类名`，按名加载。比 Java 原生 SPI（`META-INF/services/`）强在：按名加载、AOP 包装、IOC 注入、`@Activate` 自动激活。

![[dubbospi.png]]

*SPI 批注 · [[dubbospi-annotated.html]]*

✅ Dubbo3 包名改 `org.apache.dubbo`，SPI 文件名随之改；📖 `com.alibaba` 老包名认得即可。

### 4.3 Filter 链 + 隐式传参 ⭐⭐⭐

**三个 Filter 都是 AOP 环绕结构**：`invoker.invoke()` ＝ proceed（放行下一层），前段环绕前、后段环绕后。

- **LogDubboTraceFilter**：消费端 `setAttachment` 放 traceId/cspanid，提供端 `getAttachment` 收——跨服务追踪的载体。**单向一跳**，不自动回传。
- **DubboExceptionFilter**：异常分类、解包，业务异常不乱包成 RpcException。
- **DubboMetricsFilter**：环绕计时、标签计数。

`@Activate(group=PROVIDER/CONSUMER)` 声明在哪侧自动激活，框架按 group 收进链，不用手工列名单。

![[dubbofilter-annotated.png]]

![[dubboexc-annotated.png]]

![[dubbometrics-annotated.png]]

*Filter 链 / ExceptionFilter / MetricsFilter · [[dubbofilter-annotated.html]] · [[dubboexc-annotated.html]] · [[dubbometrics-annotated.html]]*

---

### 4.4 Netty：Dubbo 底下那个"收发字节"的引擎

**它是什么**：一个 Java 网络通信库。你写 `socket.read()` 这种代码又慢又容易错，Netty 把"监听端口、收字节、拆成消息、分发给处理线程"全包了。**Dubbo、gRPC、Redis 客户端、ES 客户端底下都是它**——学一次，到处认得。

**它解决的核心问题：一个线程不能只服务一个连接**

老办法（BIO，阻塞 IO）：一个客户端连上来，就占一个线程等它说话。1000 个连接＝1000 个线程，大部分线程在干等，内存爆、切换忙。

Netty 的办法（NIO，非阻塞 + 事件循环）：**少量线程盯着一堆连接，谁有数据到了就处理谁**。1000 个连接可能只要 8 个线程。

**这就是 Node 的事件循环**——你天天用的那套。`net.createServer(socket => ...)` 底下就是"一个线程轮询所有连接、有数据就回调"。Netty 是同一思想在 JVM 上的实现，只不过它能开多个事件循环线程（默认 = CPU 核数×2），每个线程管一批连接。

**本仓里它在哪**（你不会直接写它，但要知道这条线）：

```
消费方调接口
  → Dubbo 代理（看起来像调本地方法）
  → 序列化成字节
  → Netty 发出去（消费方的 event loop）
  ≈≈≈ TCP ≈≈≈
  → 提供方 Netty 收到（提供方的 event loop 监听着 20880 端口）
  → 反序列化回"接口名+方法+参数"
  → Dubbo 按接口名找到实现类，Filter 链走一圈
  → 你的 NatDubboServiceImpl.queryNat() 执行
```

**一条铁律，和 Java 那些"换线程就丢"是同一个根**：Netty 的 event loop 线程**不能做耗时操作**。一个连接的处理卡 3 秒，这个线程管的其他几百个连接全等。所以 Dubbo 把业务逻辑派给业务线程池，event loop 只收发。——这就是"IO 线程"和"业务线程"的分工。

**要不要深入**（按你的目标）：
- ⭐ **必会**：事件循环是什么、为什么不能阻塞 IO 线程、"一个连接一个线程"为什么不行。这三条面试常问，也是理解 Node 和 JVM 差异的桥。
- 📖 **认得**：Channel / Pipeline / ByteBuf 这几个词（Pipeline 就是 Netty 版的中间件链，和 Dubbo Filter 链一个思路）。
- ❌ **不用**：手写 Netty 服务、编解码器、零拷贝细节。那是框架开发者的活。

生活类比：餐厅服务员。BIO 是"一桌配一个服务员站旁边等"；Netty 是"一个服务员看十桌，谁举手去谁那"——但服务员不能帮一桌炒菜（耗时），炒菜交给后厨（业务线程池）。

---

---

## L5 · 日志治理 —— 横切主线 ⭐⭐⭐

**traceId 从四个入口进来，经 MDC 带着走，最后落盘进 ES**。散文机制在 [[08-日志治理]]。

### 5.1 基座：MDC + LogUtils

MDC 是 ThreadLocal 的 map，四个编号：traceid（一次请求全程不变）、spanid（本段）、cspanid（传给下一跳的 spanid）、DL_TAG。`logback.xml` 用 `%X{TRACE_ID}` 从 MDC 取。

![[mdcbase-annotated.png]]

*MDC 批注 · [[mdcbase-annotated.html]]*

### 5.2 入口一：HTTP

`LogMvcTraceFilter` 读 header `Didi-Header-Rid`/`Didi-Header-Cspanid`，有则继承、无则生成；`afterCompletion` 里 `MDC.clear()`——线程池复用线程，不清会串号。

![[logmvc-annotated.png]]

*HTTP 入口 · [[logmvc-annotated.html]]*

### 5.3 入口二：Dubbo

即 L4.3 的 `LogDubboTraceFilter`。提供端打印的 spanid ＝ 上游传来的 cspanid。

### 5.4 入口三：定时任务

xxl-job 没有 HTTP 请求，`XxlJobAspect` 切面自生成 traceid。

![[xxljobtrace-annotated.png]]

*定时任务入口 · [[xxljobtrace-annotated.html]]*

### 5.5 落盘与采集

`logback.xml` AsyncAppender：`discardingThreshold=0` + `neverBlock=true`——队列满时阻塞而不丢。filebeat → logstash → ES，三份 `logstash_*.conf` 对应环境差异。

![[logpipe-annotated.png]]

*落盘采集 · [[logpipe-annotated.html]]*

### 5.6 全程流向

![[traceflow-sequence.png]]

*HTTP → A → Dubbo → B 全程 · [[traceflow-sequence.html]]*

### 5.7 数据审计（附带）

`DataChangeLogInterceptor` MyBatis 插件记数据变更。![[audit-annotated.png]]

---

## L6 · 数据访问 —— MyBatis 多数据源

**8 个库，一个路由器，ThreadLocal 栈记当前该走哪个**。

### 6.1 路由三件

- `DataBaseContextHolder`：`ThreadLocal<Deque<String>>`，用栈不用单值——嵌套切库后能回到外层。
- `DynamicDataSource`（13 行）：`determineCurrentLookupKey()` 从栈顶取当前库。
- `StableDataBaseAspect`：`@StableDataBase` 注解 + `@Before` 压栈、`@After` 弹栈。

![[dsroute-annotated.png]]

*路由批注 · [[dsroute-annotated.html]]*

**决定走哪个库的时刻是"拿连接那一刻"**，不是注解那一刻。方法上没注解不报错，静默走默认库。

### 6.2 装配

`DataSourceConfig` 里 `@Primary` 的 `dataSource` 是路由器，`stableDataSource` 等是真实连接池；`@MapperScan` + `@ConditionalOnBean` 让有对应 Bean 才装。

![[dscfg-annotated.png]]

*装配批注 · [[dscfg-annotated.html]]*

### 6.3 两代 Mapper 并存

- **老（MBG）**：`selectByExample` + `*Example` 类在 `S-Entity`，SQL 在 XML。
- **新（MyBatis-Plus）**：`ExtBaseMapper` + Wrapper，SQL 由注入器生成。
- **自研注入器** `ExtLogicSqlInjector` + `MysqlInsertAllBatch`：拼一条多值 INSERT，区别于 MP 的 `saveBatch`（批量提交多条）。

![[dsmapper-annotated.png]]

![[injector-annotated.png]]

*Mapper / 注入器 · [[dsmapper-annotated.html]] · [[injector-annotated.html]]*

📖 `STABLE`/`STABLE_R` 主从读写分离属老接线；现代做法下沉 proxy。正文在 [[09-Dao 与 Entity 设计]]。

---

## L7 · 稳定性与工程化

### 7.1 异常治理

**一个业务异常从 Service 抛到前端 JSON，经三层**：`@ControllerAdvice` 接住 → `ExceptionManager` 分流 → JSON 返回。

**四路分流**：参数校验类（早返回，不报警不 log.error）；`BusinessException`（log.error，不报警）；`@Developer` 标记的第三方异常（邮件）；其余 RuntimeException（Dchat 报警 + log.error）。`@Developer` 方法级 → 类级 → 未知。报警带 TRACE_ID。

**分流闸只有一道**：`!(e instanceof BusinessException)`。业务异常是预期内的错，跳过 manager 直奔 log.error + 回 JSON；其余先进 manager 报警，第三方解完 JSON 早退，剩下的落兜底。`filterMsgBody` 按 `$e|a|b|人话` 切 4 段取最后一段给前端。

![[exchandle-annotated.png]]

![[excalarm-annotated.png]]

*全路径 / 报警分流 · [[exchandle-annotated.html]] · [[excalarm-annotated.html]]*

📖 Kafka 报警通道已注释停用，默认邮件也关；Dchat 是唯一活跃报警路。

### 7.2 指标埋点

`S-metrics-starter` 的 `MetricConfig`，HTTP 推送到 MetricClient。数据去哪见 L8 / [[10-指标上报链路]]。

![[metriccfg-annotated.png]]

*埋点入口 · [[metriccfg-annotated.html]]*

---

## L8 · 数据流转与存储分层 ⭐⭐⭐

**七类存储各管一摊，三条端到端流把它们串起来**。明细在 [[11-数据存储与分层]]。

| 流 | 入口 | 落点 | 关键类 |
|---|---|---|---|
| **A. IDC 资源指标** | `idc-meta-data` 采集 | MySQL 状态 + ES 文档 | `DubboRackResourceReportServiceImpl` → `MetricPipelineService` |
| **B. 使用率** | 采集打点 | VictoriaMetrics → MySQL 报表 → Kafka → StarRocks | `UsageDataKeeperServiceImpl` → `UseRateCloudKfk2SrHandler` |
| **C. 日志与审计** | logback | 文件 → ES | `LogMvcTraceFilter` → logstash |

### 8.1 流 A 全链路

![[metricpipe-sequence.png]]

*六泳道四阶段 · [[metricpipe-sequence.html]]*

**三个保证**：归档幂等（键＝SHA256 业务身份，重传撞键复用）；投递不丢不重（outbox 同事务 + 租约领取 + 回读核对）；以数据库为准（SQL 标 PUBLISHED 才算发布，ES 是副本）。

### 8.2 流 A 的 outbox

![[outbox-flow.png]]

*落箱与投递 · [[outbox-flow.html]]*

**归档幂等的键推导**：

![[idem-sequence.png]]

*幂等键 · [[idem-sequence.html]]*

### 8.3 索引

![[index-btree.png]]

*B+树 vs 红黑树 · [[index-btree.html]]*

### 8.4 判断一个组件是否"真在用"

**配置和工具类存在，不代表链路在跑。**必须同时满足：依赖（pom）+ 配置项（properties）+ 调用方（grep）。实例：`S-hbase-starter` 在 root pom 声明，但模块目录不存在——死配置。

---

> 🎓 看完"它怎么做的"，去 [[12-设计模式、最佳实践与设计缺陷]] 看"它做得好不好"。

## 相关笔记

- [[00-总览与学习地图]] · [[01-术语表]] · [[02-模块地图]] · [[03-POJO 与 DAO 层]] · [[04-starter 是什么]] · [[05-服务是怎么启动的]] · [[06-启动与部署]] · [[08-日志治理]] · [[09-Dao 与 Entity 设计]] · [[10-指标上报链路]] · [[11-数据存储与分层]] · [[12-设计模式、最佳实践与设计缺陷]] · [[13-Nacos 面试题设计与评分卡]] · [[14-系统生命周期全景]] · [[15-IoT与设备数据采集]] · [[16-先进设计目录]] · [[17-后端运行素养]] · [[18-改进专题]]
