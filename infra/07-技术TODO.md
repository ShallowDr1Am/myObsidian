# 🧭 07 · 学习课表：L0~L8 九层阅读清单

> 🧭 **阅读顺序 07 / 14** ｜ ⬅️ [[06-启动与部署]] ｜ ➡️ [[08-日志治理]]
>
> 🏷️ **标记语义**：★/🔴＝学习优先级；✅✅＝本仓内规范度；「核心」＝该子系统/该层目标的核心。**均不代表业界新颖或面试卖点**；基线机制标「基线必会·非亮点」。
> 🌳 **框架知识体系（超越本项目）** 见 [[后端框架技能树TODO]]：Spring/MyBatis/事务/分布式/MQ/Redis 技能清单，本表是其「infra 阅读路径」
> 📌 **定位：元文件·课表与进度，不是知识篇。** 编号 07 是稳定 ID，也是阅读路径上「基础（03-06）读完后的总课表」检查点，承上启下排布 08-14；**数字不代表学习权重**，优先级看分类与 [[00-总览与学习地图]]。

---

## 学前先看：学习载体分工（infra vs SPMS）

> 📌 **新老取舍**：老的具体接线（spring.factories key、客户端主从读分离、javax 包名、bootstrap 父容器、com.alibaba Dubbo 包名）＝📖认得即可、不背不练，新一代已换载体；⭐机制（条件装配、同类型多 Bean 要 Qualifier、事务靠代理、远程出事务、防重原子、回调鉴权）＝必学，Boot3/Lettuce/云原生/AI 新代码同样适用。练手优先 refactor-lab 与新一代等价物。

> 🎯 infra 的「事实性知识」一篇不省（那是工作对象）；「通用机制」可先用 SPMS（320 文件干净样本）学纪律，再回 infra 看大厂变形版。📌 SPMS 在 `~/Desktop/learn/podman/SPMS-Server`，对照见 [[15-IoT与设备数据采集]] / [[16-先进设计目录]]。逐篇优先级看标题记号与 [[00-总览与学习地图]]，不在此重复。

- **SPMS 替代的三块学习过程**：状态机入门（501 行单据基类 vs dgw 2984 行散落 update）、WebSocket（infra 0 命中）、IoT（infra 空白）。
- ⚠️ **用 SPMS 学纪律、用 infra 学工程**，方向别反；迁移的是模式识别能力，不是代码熟悉度。

---

## 零、先跑起来，再读代码（元·方法）

> 🔑 先跑再读。**环境/命令/端口表的唯一出处是 [[06-启动与部署]]§3.1**，不在此抄。

- **四层学习法**：①跑起来（活的直觉），②读骨架（带问题查地图），③写小测试（把机制单独钉死，**核心**），④读单测。①给直觉、③才钉死，两者都要；顺序反了会痛苦。
- **零依赖落脚点**：`S-dns-order` 纯 Mockito（不启 Spring）；`S-agent-client-service` 的 H2 路由测试；dubbo/log-starter 框架单测。③的示例见 [[10-指标上报链路]]。
- **测试里打断点**，体验接近启动调试，但零环境依赖。

---

## 进度总览

| 层      | 主题                     | 难度  | 预计    | 状态                 |
| ------ | ---------------------- | --- | ----- | ------------------ |
| L0     | 认路：项目结构与模块分类           | ⭐   | 2 小时  | 📖 已读（产出 00/02）    |
| L1     | 入口：一个服务怎么起来（**真的起起来**） | ⭐   | 半天    | 📖 已读（产出 05/06/14） |
| **L★** | **跟一条工单走（动机层，新增）**     | ⭐⭐  | 1 天   | ⬜ 未开始              |
| L2     | **自动装配（地基）**           | ⭐⭐⭐ | 2-3 天 | ⬜ 未开始              |
| L4     | **RPC：Dubbo**          | ⭐⭐⭐ | 3-5 天 | ⬜ 未开始              |
| L5     | **日志治理（主线）**           | ⭐⭐⭐ | 1-2 天 | ⬜ 未开始              |
| L6     | 数据访问：MyBatis 多数据源      | ⭐⭐  | 2 天   | ⬜ 未开始              |
| L7     | 稳定性与工程化（已压缩）           | ⭐   | 0.5 天 | ⬜ 未开始              |
| L8     | 数据流转与存储分层              | ⭐⭐⭐ | 2-3 天 | ⬜ 未开始              |

> 📌 L3 配置中心不再单列：机制见 [[05-服务是怎么启动的]]（bootstrap 鸡生蛋）与 L1；✅ 现代等价 spring.config.import=nacos:
>
> 📌 **SPMS 机制预习插入点**：L★ 之前做预习①（单据状态机纪律）；读 [[10-指标上报链路]] 之前做预习②（一致性选型坐标）；碎片时间读 [[15-IoT与设备数据采集]]。详见「学习载体分工」节。
>
> 📒 **状态口径（2026-11-30）**：本表只表阅读顺序；**完成状态以 [[后端框架技能树TODO]] 为准**——07 的 📖 指读完（读懂，L2），技能树的 ✅ 指会做（动手验收，L4）。勾选本表不代表学会。
>
> **★ 标记的三层是主菜**（L2 / L4 / L5），时间要舍得花；其余是配菜。
> **L8 是"综合题"**：前面几层都是单个机制，L8 把它们串成端到端的数据流。

### 记录格式（每项读完写这三行）

```
- ✅ 我理解到的：
- ❓ 没搞懂的：
- 🔬 想验证的（动手实验）：
```

---

## L0 · 认路：项目结构与模块分类（2 小时）

> 目标：不看笔记能说清"这个项目有哪些模块、哪些能跑、怎么区分"。

### 判断法（结论已在 02，这里只留规则）

- 📌 `<modules>` 是**平铺聚合清单**，不表达分层；分层看**依赖图**（Entity 到 Dao 到 Core 到 starter 到业务）。
- 📌 区分三类靠 **packaging + 有无 `@SpringBootApplication`/repackage**：pom 是聚合（11）、无注解是库、有注解是可启动（42）。**裸 main 不算**（S-Core 有 6 个调试 main 仍是库）。
- 📌 数可启动服务，共 42 个；陷阱：`S-public-order` 无 main、`network-device` 入口非 Java（扫 .java 会漏）。
- 逐模块地图与明细见 [[02-模块地图]]，不在此抄。


### 41 个服务的分级：哪些根本不用看

**分级结论**（git 活跃度，统计 2026-11-10）：T1 停更≥12 月 **12 个，跳过**；T2 半年~一年 **5 个，放低**；T3 活跃 **24 个，值得看**（dgw/acl 已跑通首选）。逐服务分级名单见 [[02-模块地图]]§七（端口见 06§3.1），不在此抄。

> ⚠️ **"老"不等于"可以跳过"**：`S-userate-service` 只提交过 4 次，但它是指标链的主角——
> **数据链路建好就不动了**。判死要三个信号交叉验证，缺一个都不够：
>
> | 信号 | 判死 | 判活 |
> |---|---|---|
> | git 最后提交 | > 18 个月 | < 6 个月 |
> | 表里还有没有新数据 | 最大时间戳 > 1 年 | 有近期数据 |
> | 有没有调用方 | 无任何 Dubbo 消费者 | 有消费者 |
>
> **三个都指向"死"才可以跳过。** 最确定的是 `S-ServiceSentinel`（28 个月 / 仅 2 次提交）。

### 记录

```
- ✅ 我理解到的：
- ❓ 没搞懂的：
- 🔬 想验证的：
```

---

## L1 · 入口：一个服务怎么起来（半天）

> 目标：能画出「main、容器创建、Bean 装配、监听端口」的启动时序。
> **注意**：本层**要真的把它起起来**——先读 20 行代码，然后看它跑起来（见「零」节）。

### 读什么

- [ ] `S-ServicesNet/S-acl-service/src/main/java/com/didi/AclApplication.java`（仅 20 行，是最好的样本）
- [ ] `S-ServicesNet/S-acl-service/src/main/resources/application.properties`
- [ ] 对比：`S-ServicesNet/S-acl-service/pom.xml` 只依赖 1 个数据源 starter（最简服务）

### 入口批注图（20 行逐条拆）

![[acl-annotated.png]]

交互版 [[acl-annotated.html]]。

![[aclcfg-annotated.png]]

交互版 [[aclcfg-annotated.html]]；清单里另两个文件（properties/pom）的逐条拆，回答「为什么没有数据库地址」。

### 动手：真的起起来（10 分钟）

> 手把手版：[[L1-动手-acl启动]]（你敲命令、填结论，我批）。
>
> 动画版全流程（52 秒、7 幕）：**交互版 [[acl-startup-flow.html]]**（浏览器打开，可播放/暂停/拖进度/跳幕/倍速）；导出备份 [[acl-startup-flow.mp4]]。顺序：拉配置→Bean/Tomcat→Dubbo 登记→读接口→写门禁→收尾。

选 `acl` 当样本，因为它是全项目最简的服务（53 个 Java 文件、3 张表、1 个数据源）。

命令唯一出处 [[06-启动与部署]]§3.1（编译 + EXTRA_ARGS 启动）。起来后 curl `/risk/rule/select` 看真实数据、查 Nacos 服务列表确认注册。

**观察三件事**：

1. 启动日志里，Nacos 拉配置发生在**哪一行**？在 Tomcat 起来之前还是之后？
2. 日志里有没有 `Failed to get app metadata ... dubbo://...`？**没有也正常**（原因见下方参考答案 2）。
3. 把 `username` 头去掉再调**写接口** `create`，报什么错？（读接口 `select` 不校验；门禁读 `username` 或 `CMP-Header-Auth-Username`，出自 S-cmp-starter 的参数解析器）

**参考答案（2026-12-02 动手批改回填）**：
1. 拉配置在 15–38 行（bootstrap 阶段），早于 Tomcat initialized 84 / started 345——Bean 创建依赖配置值已进 Environment。
2. 本次无 `Failed to get app metadata` 警告属正常：dgw 本地已注册、其余懒加载；`check=false`（79–82 行括号）启动只建引用代理、不校验提供方，故不挡启动。
3. 不带 username 调 create 报「[username,CMP-Header-Auth-Username]必填一项」；带 username 但缺字段报「规则名称为空」——前者被门禁拦、后者过门禁进业务校验，证明门禁只看头不看 body，且不会真插数据。

### 带什么问题

> 两个心智模型：**A 注解=开关组合、自动配置=条件装配**；**B 两段容器+配置加载先后**。缺 A 拆不出三注解/不懂 exclude；缺 B 不懂 bootstrap/顺序。

- [ ] `@SpringBootApplication` 三件套？`@SpringBootConfiguration`(配置类)+`@EnableAutoConfiguration`(按条件装 Bean)+`@ComponentScan`(扫包)。
- [ ] 为什么 exclude 数据源自动配置？自研 starter 也走 spring.factories 建 Druid 池，与官方抢建、顺序不保证；官方先跑会拿空 `spring.datasource` 建错池/双池。exclude 踢官方出局。
- [ ] 两开关各开什么？`@EnableDiscoveryClient`=Spring Cloud 注册「应用」(HTTP)；`@EnableDubbo(scanBasePackages)`=扫 `@DubboService/@DubboReference`+起 Dubbo 容器注册「接口 provider」(RPC)。
- [ ] 端口/应用名/无 DB 地址？读 `application.properties`；无 DB 地址主因=环境分离/配置集中(改配置不重打包)，⚠️ 保密是副作用非主因；bootstrap/命令行先于 application（鸡生蛋），acl 本地靠 EXTRA_ARGS 命令行喂 Nacos 地址。

### 验收标准

- [ ] 能默写 `@SpringBootApplication` 拆成的三个注解及其作用
- [ ] 能解释为什么项目要**关掉官方的数据源自动配置**（因为用自研 starter 接管）
- [ ] 能说出**真实的启动顺序**：先拉配置（bootstrap）、再建 Bean（主容器）、最后 Dubbo 暴露+注册（主容器收尾），并解释第三件**不是**独立阶段（详见 [[05-服务是怎么启动的]]）
- [ ] 📖 认得即可：Nacos 连接信息为什么只能写 `bootstrap.*` 不能写 `application.*`（老接线，知道读文件先后；✅ 现代等价见 [[05-服务是怎么启动的]]）

### 记录

```
- ✅ 我理解到的：
- ❓ 没搞懂的：
- 🔬 想验证的：
```

---

## L★ · 跟一条工单走（1 天）

> 📌 先做半天 SPMS 预习①（501 行单据基类）再读 dgw 2984 行大类。目标：**不看代码，先说清一张工单从提交到执行完发生了什么**。本层不教新技术、解决动机：技术机制是零件、工单链路是整车，先看整车再拆零件。选 dgw 不因其新（2022 老服务）而因其写链最全、缺陷最真实；风格榜样见 acl/line 与 [[12-设计模式、最佳实践与设计缺陷]]§5.1 refactor-lab。

**配图**（总索引 [[图廊 · archify 图集]]）：

![[gongdan-chain.png]]

*链路总览 · 交互版 [[gongdan-chain.html]]*

![[gongdan-state.png]]

*状态机 · 交互版 [[gongdan-state.html]]*

### 走哪条链

`POST /domain/apply`（dgw，端口见 [[06-启动与部署]]§3.1），全项目最完整的一条，12 步：

| 步 | 做什么 | 靠谁 / 在哪 |
|---|---|---|
| ① | HTTP 进来 | dgw |
| ② | 取操作人 | S-user-starter 读 username 头 |
| ③ | 参数校验 | NlbDomainApplyDto.validate()（手写 if-else，非注解） |
| ④ | 预检查 | 机房存在？端口一致？DSI 查实例？查 3 张表 |
| ⑤ | 起流程 | S-yt-starter 调倚天（本地 mock:8834） |
| ⑥ | 防重复提交 | 查 DB 未完工单（NLoadBalanceServiceImpl L518 execOrderMutex）；⚠️ 非 Redis 锁 |
| ⑦ | 连写 3 张表 | workorder_nlb_domain / workorder_lvs_vip / workorder_lvs_vport；编程式事务包裹（startOrder L126/131/135）保原子 |
| ⑧ | 工单进入 operating | 提交后 |
| ⑨ | 定时任务接管 | 每 15s 扫 operating（LoadBalanceApplyServiceImpl L2749 注册）；单实例锁 S-local-task-starter tryLock |
| ⑩ | 查外部结果 | LVS（本地 mock:8833 的 /lvs/get_status） |
| ⑪ | 回写 suc / fail | 并调倚天推流程节点 |
| ⑫ | 倚天回调 | /v1/yt/callback 推下一节点；⚠️ 无鉴权（内网信任）、TASK_AGREE 缺 break |

![[gdapply-annotated.png]]

*提交侧 ①–⑧ · 交互版 [[gdapply-annotated.html]]*

![[gdpoll-annotated.png]]

*接管侧 ⑨–⑪ · 交互版 [[gdpoll-annotated.html]]*

![[gdcallback-annotated.png]]

*回调 ⑫ · 交互版 [[gdcallback-annotated.html]]*

![[newold-annotated.png]]

*新老对照 · acl 新服务 vs dgw · 交互版 [[newold-annotated.html]]*




---

## L2 · 自动装配 —— 全项目的地基（2-3 天）★★★

> 目标：自己写一个 starter 并生效。**不懂这层，后面 Nacos/Dubbo 全是雾里看花。**

### 读什么

- [ ] **主读样板** `S-starter/S-melos-starter/.../autoconfigure/MelosAutomationAutoConfiguration.java`（2026 最新、最干净）
- [ ] `S-melos-starter/.../client/MelosAutomationClient.java` + `DefaultMelosAutomationClient.java`（接口→实现→构造器注入→单测）
- [ ] 📖 老对照：`S-datasource-intra-starter` 的 spring.factories + IntraDruidMyBatisAutoConfig、`S-redis-starter`（认得即可）
- [ ] 📖 认得 `S-starter/` 下的 `spring.factories` 即可（老载体，不必逐个数；新载体见下「2.7→3.0」问）

![[melos-annotated.png]]

*主读样板 S-melos（2026）· 交互版 [[melos-annotated.html]]*

![[autocfg-annotated.png]]

*老对照 · 自动装配入口 · 交互版 [[autocfg-annotated.html]]*

![[autocond-annotated.png]]

*老对照 · 条件装配与 starter 差异 · 交互版 [[autocond-annotated.html]]*

> 🔧 **Java 引用溯源**：import 是编译期显式（和 JS 的 export/import 同层）；隐蔽的是**运行期 Bean 接线**。四步：找 @Bean 返回点/构造器（接口→实现绑定处，如 melos L16）→ 看 spring.factories/imports 清单 → IDE Find Usages/调用链 → actuator /beans 或断点看实际注入。详见 [[04-starter 是什么]]§十一。

### 带什么问题

- [ ] **`spring.factories` 被谁读？** 启动时 SpringFactoriesLoader 扫所有 jar、按 EnableAutoConfiguration 收集类名，解析成 @Configuration 的 BeanDefinition 再实例化；见 autocfg 图。
- [ ] 两条件注解？OnBean=「已有某 Bean 才装」（缺配置不硬装）；OnMissingBean=「没有才装、用户自定义则退让」。没有它们会双份/冲突/缺配置硬装报错。
- [ ] 31 同一套模式？骨架同（factories+@Configuration+@Bean）但条件策略不一致（intra 有条件、redis 基本无条件）；📖 spring.factories 实为 24 个（31 是模块数，认得即可、不必背）。
- [ ] 2.7→3.0？改读 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`（每行一类名），不再用 spring.factories 的 EnableAutoConfiguration key。

---

## L4 · RPC —— Dubbo（3-5 天）★★★

> 目标：画出一次远程调用的完整链路；读懂 Filter 链与 RpcContext。

### 4.1 暴露与引用（基本盘）

- [ ] `S-ServicesNet/S-nat-service/src/main/java/com/didi/service/dubbo/NatDubboServiceImpl.java`（`@DubboService`）
- [ ] `S-WrokOrder/S-dns-order/src/main/java/com/didi/outside/infrastructure/gatewayImpl/StarTreeGatewayImpl.java`（`@DubboReference`）
- [ ] `S-DubboApi/S-nat-dubbo` 的接口 `IDubboNatService`
- [ ] 对照 `S-dubbo-starter/pom.xml` 的 `dubbo.version` + 它引入的 `dubbo-registry-nacos`

> 带问题：提供方怎么暴露？消费方为什么**只依赖接口**、不依赖实现？`check = false` 解决什么？`S-DubboApi` 这个模块存在的意义是什么？

![[dubbo.png]]

*Dubbo 四件套批注（提供方/消费方/契约/starter）· 源码 assets/archify/dubbo-annotated.html*

**四问速答**：暴露＝`@DubboService` 启动把「接口名+本机地址」注册到 Nacos；只依赖接口＝实现在另一进程、编译期拿不到，靠 S-DubboApi 契约+代理；`check=false`＝启动不校验提供方就绪、解启动顺序耦合；S-DubboApi＝独立契约 jar（接口+DTO）双方共享、实现不共享→解耦。

![[dubbo-rpc-sequence.png]]

*Dubbo 远程调用链时序（代理→Filter→序列化→Nacos 选址→Netty→提供方反射→回传）· 交互版 [[dubbo-rpc-sequence.html]]*

### 4.2 Dubbo SPI（Dubbo 标准扩展点·本仓用于 Filter/注册）★

- [ ] 📖 `S-dubbo-starter/src/main/resources/META-INF/dubbo/com.alibaba.dubbo.rpc.Filter`
- [ ] 📖 `S-dubbo-starter/src/main/resources/META-INF/dubbo/com.alibaba.dubbo.registry.RegistryFactory`
- [ ] 对比 Java 原生 SPI（`META-INF/services/`）的差异

> ✅ 现代：Dubbo3 用 `org.apache.dubbo` 包名，SPI 文件名随之改（📖 com.alibaba 老包名认得即可，SPI 机制不变）。

> 带问题：`名字=类名` 这格式是什么机制？Dubbo SPI 比 Java SPI 强在哪（按名加载 / AOP / IOC / `@Activate`）？

![[dubbospi.png]]

*Dubbo SPI 批注（名字=类名 / 对比 Java SPI） · 源码 assets/archify/dubbospi-annotated.html*

### 4.3 Filter 链 + 隐式传参 ★★★

- [ ] `S-dubbo-starter/src/main/java/com/didi/log/LogDubboTraceFilter.java` —— **逐行读**
- [ ] `S-dubbo-starter/src/main/java/com/didi/exception/DubboExceptionFilter.java`
- [ ] `S-dubbo-starter/src/main/java/com/didi/metrics/DubboMetricsFilter.java`

> 带问题：`@Activate(group=...)` 什么作用？`RpcContext.setAttachment()` 是什么？（这是 traceId 跨服务的载体）`invoker.invoke()` 前后各一段代码是什么结构（AOP 环绕）？

![[dubbofilter.png]]

*Filter 链+隐式传参批注（AOP 环绕 / traceId 载体） · 源码 assets/archify/dubbofilter-annotated.html*

![[dubboexc.png]]

*DubboExceptionFilter 全文批注（异常分类/解包）· 源码 assets/archify/dubboexc-annotated.html*

![[dubbometrics.png]]

*DubboMetricsFilter 全文批注（环绕计时/标签计数）· 源码 assets/archify/dubbometrics-annotated.html*

**三问解答**：
- `@Activate(group=...)`＝声明本扩展在哪侧（PROVIDER/CONSUMER）**自动激活**；框架按 group 自动收进链，不用手工列名单（可配 order/keys）。＝自动点名上场。
- `RpcContext.setAttachment(k,v)`＝把键值放进随这次请求走的上下文 attachment，随请求过网络；提供方 `getAttachment` 读回＝traceId 跨服务载体；**单向一跳**，不自动回传。
- `invoker.invoke()` 前后＝**AOP 环绕**结构：invoke＝proceed（放行下一层/真方法），前段＝环绕前、后段＝环绕后。TraceFilter 前=置上下文/后=清理只是该实例内容；通用结构是环绕（Metrics 的 after=记计时）。


### 验收标准

- [ ] 能画出：消费方调用、代理对象、负载均衡、序列化、提供方 Filter 链、真实实现
- [ ] 能解释 `@Activate` 如何让 Filter 自动织入
- [ ] 能说清 RpcContext attachment 为什么是分布式追踪的底层原理

### 记录

```
- ✅ 我理解到的：
- ❓ 没搞懂的：
- 🔬 想验证的：
```

---

## L5 · 日志治理 —— 横切主线（1-2 天）★★★

> 📖 **散文部分不在这里**：MDC 是什么、7 个字段怎么设计、日志怎么经 filebeat 和 logstash 进 ES，
> 全部在 **[[08-日志治理]]**（散文机制篇）。
> 本节只保留「**读哪几个文件 + 带什么问题**」的打卡清单——两者是互补的，不是重复。

> 目标：说清一次请求的 traceId 完整流向：HTTP 进来，A 服务经 Dubbo 调 B 服务。

### 5.1 基座：MDC + LogUtils

- [ ] `S-Core/src/main/java/com/didi/utils/log/LogUtils.java`
- [ ] `conf/log/logback.xml` 的 `logPattern`

> 带问题：**MDC 是什么？**（ThreadLocal 的 map）DL_TAG / traceid / spanid / cspanid 各是什么？`%X{TRACE_ID}` 怎么从 MDC 取值？

![[mdcbase.png]]

*日志基座 MDC+LogUtils 批注（键名/三段式/%X{} 取值）· 源码 assets/archify/mdcbase-annotated.html*

### 5.2 入口：HTTP 进来的 traceId

- [ ] `S-starter/S-log-starter/src/main/java/com/didi/filter/mvc/LogMvcTraceFilter.java`
- [ ] `S-starter/S-log-starter/src/main/resources/META-INF/spring.factories`

> 带问题：header `Didi-Header-Rid` / `Didi-Header-Cspanid` 从哪来？没有就怎么生成？为什么要在 `afterCompletion` 里 `MDC.clear()`？

![[logmvc-annotated.png]]

*HTTP 入口 traceId 批注（继承/生成/回写/即清） · 源码 assets/archify/logmvc-annotated.html*
> **动手**：这个 Filter 可以脱离 Spring 直接 `new` 出来测——`MockHttpServletRequest` + 断言 MDC 内容，无需启动服务。

### 5.3 跨服务：Dubbo 透传

- [ ] 回看 L4.3 的 `LogDubboTraceFilter.java`（这次带着日志视角读）

> 带问题：**消费端怎么把 traceId 传给提供端？** 为什么提供端打印的 spanid 就是上游传来的 cspanid？

![[dubbofilter.png]]

*Dubbo 透传批注（复用 L4.3 全文图） · 源码 assets/archify/dubbofilter.html*

### 5.4 定时任务：无上游请求怎么办

- [ ] `S-starter/S-log-starter/src/main/java/com/didi/filter/xxljob/XxlJobAspect.java`

> 带问题：xxl-job 任务没有 HTTP 请求进来，traceId 从哪来？

![[xxljobtrace.png]]

*定时任务 traceId 批注（切面自生成） · 源码 assets/archify/xxljobtrace.html*

### 5.5 落盘与采集

- [ ] `conf/log/logback.xml`（Appender / 滚动策略 / AsyncAppender）
- [ ] `conf/log/logstash.conf`（另有 `logstash_online.conf` / `logstash_pretest.conf`，对比差异）

> 带问题：为什么异步日志要不丢？`discardingThreshold=0` + `neverBlock=true` 何意？日志怎么进 ES？

![[logpipe.png]]

*落盘与采集批注（异步权衡+logstash→ES） · 源码 assets/archify/logpipe.html*

### 5.6 数据审计（附带）

- [ ] `S-starter/S-datasource/src/main/java/com/didi/sql/DataChangeLogInterceptor.java`（MyBatis 插件，记数据变更）

![[audit-annotated.png]]

*数据审计批注（复用 §24 图） · 源码 assets/archify/audit-annotated.html*

### 验收标准

- [ ] 能画出 **HTTP 入口、A 服务、Dubbo 调用、B 服务** 全程 traceId/spanid 的流向图
- [ ] 能解释"为什么 B 的 spanid 等于 A 的 cspanid"

![[traceflow-sequence.png]]

*traceId/spanid 全程流向时序（HTTP→A→Dubbo→B）· 交互版 [[traceflow-sequence.html]]*

### 记录

```
- ✅ 我理解到的：
- ❓ 没搞懂的：
- 🔬 想验证的：
```

---

## L6 · 数据访问 —— MyBatis 多数据源（2 天）

> 📖 **这一层的正文在 [[09-Dao 与 Entity 设计]]**——路由机制、两代 Mapper 风格、批量插入注入器、变更审计都在那里。
> L6 是**打卡清单**，09 是**解释**。先看 09 再回来勾这里。

> 目标：说清一个 `selectById` 到底连到哪个库、谁决定的、以及为什么仓库里同时有两套 Mapper 写法。

### 读什么（🔴 必读在前，加起来不到 100 行）

- [ ] 🔴 `S-starter/S-datasource/src/main/java/com/didi/DynamicDataSource.java`（**13 行**，路由落点）
- [ ] 🔴 `.../DataBaseContextHolder.java`（**37 行**，`ThreadLocal<Deque>` 栈，嵌套切库靠它）
- [ ] 🔴 `.../DataBaseType.java`（**8 个库**；📖 `STABLE`/`STABLE_R` 主从读写分离属老接线、认得即可。✅ 现代：读写分离下沉 proxy、客户端单 endpoint，如 Redis 用 Lettuce 单 endpoint+proxy）
- [ ] 🔴 `S-datasource-stable-starter/.../StableDataBaseAspect.java`（注解、切面、压栈/弹栈 的标准套路）
- [ ] 🔴 任意服务的 `com/didi/config/DataSourceConfig.java`（`@Primary` 的 `DynamicDataSource` 怎么组装路由表）
- [ ] `S-datasource-intra-starter/.../IntraDruidMyBatisAutoConfig.java`（`@MapperScan` + `@ConditionalOnBean` 装配）
- [ ] `S-starter/S-datasource/.../ExtLogicSqlInjector.java` + `injector/MysqlInsertAllBatch.java`（自研 SQL 注入器）
- [ ] `S-Dao/S-common-dao/.../ExtBaseMapper.java`（MyBatis-Plus 基接口）与 3 个 `*TypeHandler`

![[dsroute.png]]

*动态数据源路由批注（路由器/切库栈/切面）· 源码 assets/archify/dsroute-annotated.html*

![[dscfg.png]]

*数据源装配批注（@Primary 路由表 + MapperScan）· 源码 assets/archify/dscfg-annotated.html*

![[injector-annotated.png]]

*自研 SQL 注入器批注（复用既有图）· 源码 assets/archify/injector-annotated.html*

![[dsmapper.png]]

*ExtBaseMapper+TypeHandler 批注 · 源码 assets/archify/dsmapper-annotated.html*

### 带什么问题（答不上就回 09 查）

- [ ] 一次 `selectById` 在哪一刻决定走哪个库？（**拿连接那一刻**，不是注解那一刻）
- [ ] `DataBaseContextHolder` 为什么用 `Deque` 而不是 `String`？（嵌套调用要能回到外层）
- [ ] 方法上**没有任何注解**时会怎样？（不报错，静默走 `setDefaultTargetDataSource`）
- [ ] 服务启动类为什么要 `exclude = {DataSourceAutoConfiguration.class}`？
- [ ] `S-datasource` 没有 `spring.factories`、按域 starter 有——差别在哪？
- [ ] 165 个 Mapper 里为什么 51 个是 `selectByExample`、58 个是 `BaseMapper`？`*Example` 为什么在 `S-Entity` 里？
- [ ] `mysqlInsertAllBatch` 和 MyBatis-Plus 的 `saveBatch` 差在哪？
- [ ] `MysqlChangeContext` 和 `DataBaseContextHolder` 是两个独立 ThreadLocal，各管什么？为什么都会在异步线程里丢？

### 动手（不需要 MySQL）

- [ ] 跑现成测试：`cd S-ServicesIntra/S-agent-client-service && mvn test -Dtest=DataSourceRoutingDbTest`
      （同目录还有 `DataSourceConfigTest` / `StableDataSourceAspectTest`）
- [ ] 或跑 `S-ServicesIntra/S-agent-client-service` 的 H2（`MODE=MySQL`）测试验证一个 Mapper
- [ ] 挑一个 MySQL 专有函数（如 `GROUP_CONCAT`，全项目 **13 个文件**在用）看 H2 是否兼容

### 验收标准

- [ ] 📖 认得这条链即可（不必默画，主从读写分离属老接线）：`@StableDataBase → Aspect(@Before) → ThreadLocal 栈 → DynamicDataSource.determineCurrentLookupKey() → 路由表 → stableDataSource`；⭐ThreadLocal 路由机制必学
- [ ] 能说清 `dataSource`（`@Primary` 的路由器）和 `stableDataSource`（真实连接池）两个 bean 的区别
- [ ] 看到一个 Mapper 能立刻判断它是 MBG 老风格还是 MP 新风格，并知道去哪找 SQL（`S-Dao/**/*.xml` 还是 Wrapper）
- [ ] 能解释为什么**不能**用 H2 顶替 MySQL 启动整个服务（JSON 函数不兼容 + Nacos 硬依赖）

### 记录

```
- ✅ 我理解到的：
- ❓ 没搞懂的：
- 🔬 想验证的：
```

---

## L7 · 稳定性与工程化（0.5-1 天）

> 目标：说清"出错时怎么被兜住、怎么被看见"。
> **已压缩**：原版有 2 天，其中一半花在 tar.gz 部署流程上——那是运维动作，不是架构。
> 现在有 `svc.sh` 直接 `java -jar` 起服务，学习阶段不需要读打包脚本。

### 7.1 异常治理（基线必会·非亮点）

> 定位澄清：本节**不是日志核心**（日志核心＝L5 MDC/traceId/落盘采集）；原标题「核心」仅指 L7 稳定性目标（出错怎么兜住＋被看见）的核心。机制本身（@ControllerAdvice 全局兜底）是 Spring **基线操作**、家家都有，属必会底线而非差异化亮点；稍值得讲的是分流/报警路由/不泄内部等**决策**，真亮点在动态数据源、Dubbo SPI/trace 透传、RAG/taskgraph 等处。

- [ ] `S-starter/S-exception-reslove-starter/src/main/java/com/didi/exception/ExceptionManager.java`
- [ ] ↑ 同目录 `GlobalDefaultExceptionHandler.java`

> 带问题：一个业务异常从 Service 抛出，到变成前端看到的 JSON，中间经过几个类？
> `BusinessException` 和 `RuntimeException` 的处理路径有什么不同？

![[exchandle.png]]

*异常治理批注（抛出→JSON 全路径/报警分流） · 源码 assets/archify/exchandle-annotated.html*

![[excalarm.png]]

*异常治理②报警与通知批注（EM 中和版·真实骨架+同型省略+三级定位/Dchat 主路/Kafka 停用） · 源码 assets/archify/excalarm-annotated.html*

### 7.2 指标埋点（接 L8）

- [ ] `S-starter/S-metrics-starter/src/main/java/com/didi/metrics/MetricConfig.java`

> 带问题：埋点的数据最终去哪了？（答案在 [[10-指标上报链路]]——这里只要知道入口在哪）

![[metriccfg.png]]

*指标埋点入口批注（MetricClient HTTP 推送） · 源码 assets/archify/metriccfg-annotated.html*

### 附：部署流程（可选）

运维动作非架构，见 [[06-启动与部署]]§一，不展开。

### 验收标准

- [ ] 能说清一个异常从抛出到返回的完整路径
- [ ] 能指出埋点入口在哪个 starter，数据流向哪一层

### 记录

```
- ✅ 我理解到的：
- ❓ 没搞懂的：
- 🔬 想验证的：
```

---

## L8 · 数据流转与存储分层（2-3 天）★★★

> 目标：**把前面几层的单个机制串成端到端的数据流。**这是本 TODO 的综合题。
> 方法：不启动项目，而是**画图 + 自我批改 + 写小测试验证**。

> **为什么这层最重要**：代码会变，数据流不会。一个 Service 可以被重写十次，
> 但"原始打点到时序库到聚合到 Kafka 到分析库"这条骨架几年不变。
> 抓住骨架，换任何实现都能快速定位。

### 8.1 先读两份文档

- [ ] [[10-指标上报链路]] —— outbox / 幂等键 / 租约+CAS / 发布前可见性断言
- [ ] [[11-数据存储与分层]] —— 七类存储边界 / 三条端到端数据流 / 选型判据

### 8.2 三条流（选一条吃透，再横向对比）

| 流 | 入口 | 落点 | 关键类 |
|---|---|---|---|
| **A. IDC 资源指标** | `idc-meta-data` 采集 | MySQL 状态 + ES 文档 | `DubboRackResourceReportServiceImpl` → `MetricPipelineService` |
| **B. 使用率** | 采集打点 | VictoriaMetrics → MySQL 报表 → Kafka → StarRocks | `UsageDataKeeperServiceImpl` → `UseRateCloudKfk2SrHandler` |
| **C. 日志与审计** | logback | 文件 → ES | `LogMvcTraceFilter` → logstash |

### 8.3 五步啃法（每条流按这个顺序）

```
① 找入口      谁产生这条数据？（xxl-job / HTTP / MQ 消费）
② 找落点      最终存在哪个库/索引/表？
③ 找中间态    中间经过哪些存储？为什么不能一步到位？
④ 找确保      丢了怎么办？重复怎么办？多久能查到？
⑤ 再读代码    只读第 ② 步定位到的那几个类
```

> **第 ⑤ 步才碰代码**，而且只读定位到的那几个——**编码是其次，梳理数据流转才是主线。**

### 8.4 带什么问题（能答上来说明真懂了）

- [ ] 使用率的原始打点存在哪？为什么不存 MySQL？
- [ ] `report_userate_*` 是谁写的？数据从哪来？
- [ ] `Kfk2Sr` 里的 `Sr` 指什么？谁把数据装进 Sr？（答案在仓库外）
- [ ] 为什么指标链路要 outbox，而使用率链路直接发 Kafka 就行？
- [ ] 同一个"机柜利用率"，`idc_cabinet_utilization_snapshot` 和 ES 里的指标文档有什么区别？为什么要两份？

### 8.5 动手（不启动，写测试）

- [ ] 给 `MetricJson` 写一组测试：`canonical` 顺序无关性、`hash` 幂等性、`key` 的可复现性
- [ ] 给 `MetricOutboxService.checkSameContent` 写测试：**同 key 不同内容必须抛 `OUTPUT_CONFLICT`**
- [ ] 读 `MetricJobMapper` 的 `claim`（CAS 抢任务），写出"两个 token 抢同一行只有 1 个成功"的测试思路

### 验收标准

- [ ] 能画出流 A 的完整时序图（不看 [[10-指标上报链路]]，然后对照批改）
- [ ] 能说清"为什么明细不落 MySQL"这个决策背后的**查询形态**判据
- [ ] 能指出一个"看着有、其实没用"的组件（如 `S-hbase-starter`）

### 记录

```
- ✅ 我理解到的：
- ❓ 没搞懂的：
- 🔬 想验证的：
```

---

## 附：判断一个组件是否"真在用"的方法

🔑 学这个项目最重要的判断：**配置和工具类存在，不代表链路在跑。**

必须同时满足三件事，缺一个都可疑：

```
依赖声明（pom.xml） + 配置项（properties） + 有调用方（grep）
```

实例：`S-hbase-starter` 在 root pom 里声明了，但**模块目录不存在**、无任何客户端代码，是死配置。

---

> 🎓 **走完 L0~L8 之后**，去 [[12-设计模式、最佳实践与设计缺陷]] 换个视角：
> 前八层教你「**它怎么做的**」，这一份教你「**它做得好不好**」——哪些值得抄、
> 哪些是当年取舍、以及每处对应哪个设计模式。面试和评审时，这部分比"能背流程"值钱。

## 相关笔记

- [[00-总览与学习地图]] · [[01-术语表]] · [[02-模块地图]] · [[03-POJO 与 DAO 层]] · [[04-starter 是什么]] · [[05-服务是怎么启动的]] · [[06-启动与部署]] · [[07-技术TODO]] · [[08-日志治理]] · [[09-Dao 与 Entity 设计]] · [[10-指标上报链路]] · [[11-数据存储与分层]] · [[12-设计模式、最佳实践与设计缺陷]] · [[13-Nacos 面试题设计与评分卡]] · [[14-系统生命周期全景]] · [[15-IoT与设备数据采集]] · [[16-先进设计目录]] · [[17-后端运行素养]]
