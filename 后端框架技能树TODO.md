# 后端框架技能树 · TODO

定位：**框架知识体系**（知识维度，超越 infra 项目）。与 [[07-技术TODO]] 互补——07 是「怎么读 infra」的阅读课表（项目维度），本表是「后端框架要会什么」的技能清单，抓手列指向 07 对应层与真实代码。

**目标（2026-11-19 明确）**：成为 **Java 为主的开发，Spring Boot 是主轴**。其余各块不是并列学科，而是挂在 Boot 集成面上的能力：事务=spring-tx、Redis=RedisTemplate/Lua、MQ=spring-kafka、分布式=Spring Cloud Alibaba（Nacos/Dubbo，工作栈）。
**双轨策略**：工作读 infra（Boot 2.7.17 + Dubbo + Nacos），自读写 Boot 3.x + Java 17/21——两轨差异本身就是知识点（jakarta / AutoConfiguration.imports / 虚拟线程）。
**背景**：Node 全栈（NestJS + BullMQ + TypeORM + Redis，代表项目 audit-server）。存量不是零：见「Node 存量映射」，缺的是 Java 实现视角、语言手感与并发地基。
**主线实战**：audit-server → Spring Boot 3 移植（毕业项目，见下文 M1–M5）。从第 2 周开始写，**语言核心在写项目时按需补，不孤立学语言**。

**状态标准（从严）**：
- ✅ 掌握：能讲清原理 + 能动手写 + 能排查问题，三者齐全，**且附产出物**（可跑的测试 / 复现脚本 / EXPLAIN 前后记录 / 不看笔记的讲解记录，至少其一，路径写进抓手列）。没有产出物不得标 ✅。
- 🔶 已接触：在代码里见过 / 部署过 / 讨论过 / **Node 侧实现过但 Java 侧未验证**，未系统学
- ⬜ 未开始

**验收取向**：优先「复现 / 排查」，而非「默画」。默画是面试代理指标，容易变成背图；每条 ✅ 至少包含一个动手动作（断点观察、复现失效、EXPLAIN 验证），默画只作补充。

**维护规则**：每次学习后由 agent 更新——新接触 → 🔶（附证据）；通过验收 → ✅（附产出物路径）；发现新知识点 → 加条目。每次变更记入文末「更新日志」。回复只给答案（结论＋讲解＋类比＋必要的图）；过程性叙述（回源核对/作图/改文档/记日志/请刷新）一律不进回复正文，文档/图廊/日志等记录静默完成。

**表达纪律（2026-11-19 用户指令）**：减少文字，图先于文、数字先于形容。每个知识点的讲解 = 1 张 archify 图 + 一组可验证数字（端口/间隔/行数/表数）+ 1 个验证动作；聊天回复只留结论与链接，长内容进图的卡片。图按「先预测 → 对照图 → 代码/CLI 验证一点」三步循环使用。图产物已入库：`assets/archify/`（HTML 交互版 + PNG 预览）。**图文件收敛在 `assets/archify/` 单目录、[[图廊 · archify 图集]] 为总索引；各笔记在对应知识点就地内联嵌相关图（PNG + 交互版链接）**；再生成仍在 podman/.archify/，完成后按图廊维护三步同步。**立场（2026-11-19 用户指令）：学项目 ≠ 审项目，也不把历史约定当规范教**——三层标注：📌 项目事实（含历史约定，中性；符合官方默认的写明）/ ⚠️ 机制易误判点 / **✅ 最佳实践规范（重点：正确规范 + 现代替代，自己新项目该怎么写）**；无学习价值的挑毛病判词直接删（见修订五、六）。**白话标准（2026-11-20 用户指令）：解释句内不出现未解释的技术名词（private/final/哈希/构造器等须同句译白），每点配一个生活类比；压缩术语不算白话（见修订十一）。**语言升级（2026-11-20 用户指令）：类比只用生活场景，不再借其他框架（NestJS/Babel/prisma 等）解释；解释用完整自然句，不用 ≈/→/= 等符号速记（见修订十三）。**学习范围（2026-11-20 用户指令）：文档与例子围绕 2026 年仍在使用的服务（✅/○ 优先）；⚠️ 转冷服务只作机制示例并显式标注；⛔ 停更服务只在全量清单/历史对照中出现并标停更日期（见修订十四）。****讲解方法（2026-11-20 用户指令）：每个知识点用『不用它怎么做 / 用了之后怎么做』对照讲——先给手工版代码或流程，再给框架版，列差异表（谁做/成本/出错点）；首例见 03§9.4 不用vs用（见修订十五）。**对照以图为主：代码不单独成段、只作图旁佐证，避免无场景代码造成迷惑（见修订十六）。**代码拆解批注图（2026-11-30 用户指令）：对代码的具体拆解用『源码高亮+编号批注卡』图（首例 acl-annotated），文字信息尽量图化（见修订三十八）。**

## 进度总览（2026-12-22 修订一百三十二）

| 块 | 条目 | ✅ | 🔶 | ⬜ |
|---|---:|---:|---:|---:|
| 前置A：Java 语言核心 | 7 | 0 | 2 | 5 |
| 前置B：并发与 JVM | 7 | 0 | 0 | 7 |
| Spring 全家桶（主轴） | 12 | 0 | 7 | 5 |
| MyBatis | 8 | 0 | 5 | 3 |
| 事务与 MySQL 索引 | 11 | 0 | 5 | 6 |
| 分布式基础 | 9 | 0 | 6 | 3 |
| MQ | 9 | 0 | 5 | 4 |
| Redis | 9 | 0 | 3 | 6 |
| **合计** | **72** | **0** | **33** | **39** |

> **进度只在这一个文件记。** [[07-技术TODO]] 的「阅读路线」只记📖读完没有，不记会做与否；本表记"能讲+能写+能排查"。两边口径不同：infra 九层已读完（07 全📖），对应这里的 🔶（读过了、还没动手验收）。
>
> 现状判断：接触面广（33 项 🔶），但没有任何一项达到「能讲+能写+能排查」——下一步不是再读，是挑条目动手。**下一步不是扩大接触面，是把 🔶 转 ✅，且全部围绕 Spring Boot 主轴转。**
> 二次修订：① 确立 Spring Boot 主轴 + 双轨策略（工作 2.7 / 自写 3.x）；② 新增前置A 语言核心（6 条）、虚拟线程、Boot 3 差异、Web 工程三件套；③ 新增毕业项目「audit-server → Boot 3 移植」M1–M5；④ 工作向条目改注「迁移价值低但工作必需」。

## Node 存量映射（audit-server → Java）

> 别从零学。以下概念在 Node 侧已有**跑着的实现**，学 Java 对应物时先回忆「我当时怎么做的」，再看差异。

| audit-server 已有 | Java / infra 对应物 | 对应技能树条目 |
|---|---|---|
| NestJS Module / @Injectable 依赖注入 | Spring IoC / 自动装配 | Spring 块 |
| reflect-metadata @PMeta/@Assertion（手搓 TS 版注解 + 迷你 DI） | Java 注解 + 反射 | 前置A 反射与注解、IoC/AOP 原理 |
| Middleware / Interceptor / Guard | AOP / Filter / HandlerInterceptor | AOP、MVC 请求链、Security |
| BullMQ 重试+退避 + failed 死信告警 | MQ 生产确认 / ack / 死信队列（spring-kafka） | MQ 消息可靠性、积压与死信 |
| RateLimitLock 滑动窗口限流 | Redis + Lua 限流 / Sentinel | Redis pipeline/Lua |
| axios 无 timeout → 事件循环挂满级联 | Dubbo 超时/重试/check=false、连接池 | RPC 原理、前置B 连接池 |
| SIGTERM 优雅关闭 + /health 探针 | Boot actuator / readiness / K8s 探针 | 毕业项目 M1 |
| TypeORM ds.query / 连接池 | MyBatis / Druid | MyBatis 块、前置B 连接池 |
| vm 沙箱 + Proxy 膜（执行不可信代码） | #{} 预编译 vs ${} 注入 | MyBatis #{} vs ${} |
| 两阶段惰性执行（build 收集 → execute 求值） | Wrapper 构建 SQL → Executor 执行 | MyBatis-Plus Wrapper、毕业项目 M5 |
| 结构化日志 + 请求上下文 | MDC（ThreadLocal）+ traceId 透传 | 分布式追踪、前置B ThreadLocal |
| Jest / supertest 单测 | JUnit5 + Mockito + @SpringBootTest | 前置A 测试、Spring 测试切片 |

> **最大的范式差**：Node 单线程事件循环 → JVM 多线程 + 线程池 + ThreadLocal。Node 里上下文由异步链天然携带（AsyncLocalStorage），Java 里上下文绑在线程上，**换线程就丢**——这是 infra 多处易误判现象的共同根源（MDC 丢、切库栈丢、事务失效）。Java 21 虚拟线程是两种范式的汇合点，见前置B。

## 前置A：Java 语言核心（写 Java 的手感，在毕业项目里按需补）

| 状态 | 知识点 | 验收标准 | 已有抓手 |
|---|---|---|---|
| ⬜ | 集合与 HashMap 原理 | 讲清数组+链表+红黑树、扩容与 hash 冲突；ConcurrentHashMap 与 HashMap 差异 | 日常最高频、面试必问；JS Map 对照 |
| ⬜ | 泛型与类型擦除 | 讲清擦除、? extends/super 通配符；读懂 infra 的泛型 Result/Page | S-Core 的 Result/Page；TS 泛型对照（擦除是最大差异） |
| 🔶 | 反射与注解 | 用反射写一个迷你 @PMeta：注解定义 + 扫描 + 元数据导出 | 读过大量 Java 注解；audit-server 手搓 reflect-metadata 版（**迁移最快的一条**，毕业项目 M5 直接验收） |
| ⬜ | Stream / Lambda / Optional | 把一段 for 循环聚合改写成 Stream；说出 Optional 的误用 | JS 数组方法同构；注意并行流与副作用 |
| ⬜ | Maven 与工程规范 | 讲清依赖仲裁/scope/BOM；读懂 infra 16 模块 pom；过一遍阿里 Java 开发手册 | 07-L0 模块分类；pnpm workspace 对照 |
| ⬜ | JUnit5 + Mockito | 写参数化测试 + mock 掉一个 Dubbo 依赖 | network-device-service 605 个 @Test 现成基建；NestJS Jest 经验 |
| 🔶 | 三阶段生成模型（编译/启动/运行时） | 任一「看不见」现象答出谁生成/哪个阶段/证据在哪；复述代理链与行→对象四步 | 首轮自检 3❌ 簇纠正；图廊§6 + [[框架认知 — 三阶段生成模型]] |

> 学法纪律：**不孤立刷语言题**。每条都在毕业项目或 infra 单测里遇到时补，补完立刻用。

## 前置B：Java 并发与 JVM（Node 转 Java 的地基）

| 状态 | 知识点 | 验收标准 | 已有抓手 |
|---|---|---|---|
| ⬜ | 线程池模型 | 讲清 Tomcat 线程池 vs Node 事件循环；写 ThreadPoolExecutor demo 触发一次拒绝策略 | Node 单线程直觉是对照基线 |
| ⬜ | ThreadLocal 与异步丢失 | 复现 @Async/线程池里 MDC/切库上下文丢失，说出修复方案（装饰器/TransmittableThreadLocal） | 07-L6「为什么异步线程里会丢」；Node AsyncLocalStorage 对照（**快赢批**） |
| ⬜ | 锁与 CAS | 写一个并发丢更新的计数器，分别用 synchronized/Lock/原子类修好 | Redis 域锁已 🔶，对比线程级 vs 进程级 |
| ⬜ | CompletableFuture 异步编排 | 把串行出站调用改写成并行聚合 + 超时控制 | audit-server Promise.all / 惰性求值 |
| ⬜ | 连接池（Druid/HikariCP） | 讲清 maxActive/等待队列，复现一次连接耗尽报错 | infra 用 Druid；TypeORM 连接池对照 |
| ⬜ | JVM 内存与 GC 概览 | 讲清堆/栈/元空间，认出常见 OOM 类型；**不深入调优** | — |
| ⬜ | 虚拟线程（Java 21） | 讲清载体线程/pinning；对比 Node async 与传统线程池 | Node async 直觉是最佳入口；Boot 3.2+ 一行配置开启 |

> 范围纪律：本块目标是「够看懂框架行为」，不是 JVM 调优专家。**线程池 + ThreadLocal 两条是后面所有块的前置**，其余按需补。

## 一、Spring 全家桶（主轴）

| 状态 | 知识点 | 验收标准 | 已有抓手 |
|---|---|---|---|
| 🔶 | IoC 容器与 Bean 生命周期 | 默画生命周期图，指出 AOP 代理在哪一步生成；**断点停在 BeanPostProcessor 验证一次** | 读过大量 @Configuration/@Bean（DataSourceConfig 等）；audit-server 手搓过迷你 DI |
| ⬜ | 循环依赖与三级缓存 | 讲清为什么三级、构造器注入为何无解 | —（面试向：Boot 2.6+ 默认禁止循环引用，知道即可别重投入） |
| 🔶 | AOP 原理（JDK 代理 vs CGLIB） | 能写 @Around + 讲清自调用失效原因，**亲手复现一次失效** | **已手写 @Timed 切面**；读过 StableDataBaseAspect；NestJS Interceptor 同构 |
| 🔶 | 自动装配与 starter | 手写一个生效的 starter + 讲清 Boot 3 的变化 | 31 个 starter，[[04-starter 是什么]]，07-L2 |
| 🔶 | Spring MVC 请求链 | 默画 DispatcherServlet 全链 + SseEmitter 异步位置 | 追过 AI 助手 controller→SSE 全链（agent/01） |
| 🔶 | Boot 启动过程 | 讲清 bootstrap 父容器→主容器→注册暴露的顺序 | [[05-服务是怎么启动的]]，实跑过 acl/dgw |
| 🔶 | @ConfigurationProperties/@RefreshScope | 讲清配置刷新时 Bean 怎么重建 | LlmPlatformProperties + Nacos 动态配置 |
| 🔶 | 事件机制 ApplicationEvent | 写一个事件驱动解耦的小例子 | InfluxdbTemplate 的 @EventListener；audit-server @OnWorkerEvent 同构 |
| ⬜ | Spring 测试切片 | 不启服务写 ApplicationContextRunner 自动装配测试 | 07-L2 已布置未做 |
| ⬜ | Spring Security 过滤链 | 讲清认证授权过滤器顺序 | infra 用自研 S-user-starter，可对比；NestJS Guard 对照 |
| ⬜ | Boot 3 vs 2.7 差异 | 讲清 jakarta 命名空间 / AutoConfiguration.imports / Java 17 基线；同一个 starter 在两轨各跑一次 | infra 是 2.7.17（工作轨）；毕业项目用 Boot 3（自写轨） |
| ⬜ | Web 工程三件套：校验/异常/响应 | @Validated + @RestControllerAdvice + 统一 Result，写一个完整 CRUD | 07-L7 ExceptionManager；audit-server main.ts 异常兜底 / NestJS Pipe 对照（毕业项目 M1 验收） |

## 二、MyBatis

| 状态 | 知识点 | 验收标准 | 已有抓手 |
|---|---|---|---|
| ⬜ | 核心执行链 | 默画 SqlSession→Executor→StatementHandler→ResultSetHandler | — |
| ⬜ | #{} vs ${} 与 SQL 注入 | 讲清预编译，**在 infra 代码里找出真实 ${} 风险点** | [[12-设计模式、最佳实践与设计缺陷]] 已列 ${} 注入面；audit-server 沙箱加固是同一安全思维（**快赢，第一批**） |
| 🔶 | MyBatis-Plus BaseMapper/Wrapper | 手写条件查询 + 讲清 Wrapper 怎么变 SQL | [[03-POJO 与 DAO 层]]、[[09-Dao 与 Entity 设计]]；audit-server 两阶段惰性执行同构 |
| 🔶 | 两代 Mapper 风格（MBG vs MP）·工作向 | 看到 Mapper 立刻判断风格、知道去哪找 SQL | infra 实测 51 个 Example + 58 个 BaseMapper（公司特有、迁移价值低，**但工作必需**） |
| 🔶 | 多数据源路由 | 默画切库链 + 讲清 ThreadLocal 嵌套栈 | DynamicDataSource（13 行）+ AI 助手接线，07-L6；**前置：前置B ThreadLocal** |
| 🔶 | 插件机制 Interceptor | 讲清四大可拦截对象，写一个简单插件 | DataChangeLogInterceptor（数据审计） |
| 🔶 | 自定义 SQL 注入器/批量插入 ·工作向 | 讲清 mysqlInsertAllBatch 与 saveBatch 差异 | ExtLogicSqlInjector，[[09-Dao 与 Entity 设计]]（公司特有，工作必需、课外优先级低） |
| ⬜ | 一级/二级缓存 | 讲清为什么生产几乎不开二级缓存 | — |

## 三、事务与 MySQL 索引

| 状态 | 知识点 | 验收标准 | 已有抓手 |
|---|---|---|---|
| 🔶 | ACID 与实现原理 | 讲清 redo/undo/MVCC 各保证哪个特性；**回滚被打断为什么能接着撤**（undo 持久+隔离不可见+提交标记原子） | 01 术语表 四·五 事务条目（转账类比/饭店点单类比）；dgw startOrder 编程式事务 07-L★ gdapply 图 ⑤⑧ |
| ⬜ | @Transactional 失效场景 | ⭐面试高频；先过一遍再动手。 列举自调用/非 public/异常吞掉/rollbackFor 四类 + 代理原因，**复现自调用失效一次** | —（**快赢，第一批**；与 AOP 自调用失效同根） |
| ⬜ | 传播行为 | 讲清 REQUIRES_NEW 与 NESTED 的区别 | — |
| ⬜ | 隔离级别与锁 | 讲清 RR 下间隙锁如何防幻读 | — |
| 🔶 | 编程式事务 | 写一个「原子写多表」的准入式事务 | WebChatTurnAdmissionService（PG 事务建会话+写两条消息）；TypeORM queryRunner 对照 |
| 🔶 | 事务的分布式边界 | 讲清 @Transactional 为什么跨不了服务/库 | 工单链第⑦步事务写 3 表（07-L★） |
| 🔶 | 分布式事务方案 | 讲清 outbox/本地消息表，对比 TCC/Saga | [[10-指标上报链路]] outbox+幂等键 |
| 🔶 | select for update | 讲清悲观锁在准入里的作用 | findOwnedActiveForUpdate（会话准入） |
| ⬜ | B+ 树与联合索引 | 为工单表一条真实查询设计联合索引，讲清最左前缀/覆盖索引 | 本地 MySQL 333 张真实表（infra-mysql:13306） |
| ⬜ | EXPLAIN 与慢查询定位 | 在 infra 里找一条全表扫描 SQL 并优化，记录 EXPLAIN 前后对比 | 同上，容器已在跑 |
| ⬜ | 索引失效场景 | 复现函数包列/隐式类型转换/like '%x' 三类失效 | 同上 |

## 四、分布式基础（工作栈：Spring Cloud Alibaba + Dubbo，跟 07 课表节奏）

| 状态 | 知识点 | 验收标准 | 已有抓手 |
|---|---|---|---|
| 🔶 | 注册/配置中心 Nacos | 讲清三级隔离 + bootstrap 加载 + AP 模型 | 本地部署+26 份配置导入，[[13-Nacos 面试题设计与评分卡]] |
| 🔶 | RPC 原理（Dubbo） | 默画代理→负载均衡→序列化→Filter 链 | 读过 @DubboService/Reference/三个 Filter，07-L4 未打卡；audit-server axios 级联教训是超时/重试的反面案例 |
| 🔶 | 分布式锁 | 讲清 tryLock+释放判断+误删防护；⚠️ 实验记录01 系 **agent 演示，非用户动手**（修订二十五更正），用户验证未开始 | 工单 Redis 域锁 + SingleFlightGuard + 参考 `podman/实验记录-01-Redis故障演练.md`（演示，先自己跑再读） |
| 🔶 | 幂等设计 | 设计一个幂等提交接口（唯一键/token/CAS/状态机） | MetricJson hash + outbox；AI 助手 81 处幂等引用 |
| 🔶 | 分布式追踪 | 默画 HTTP→Dubbo 的 traceId/spanId 流向 | [[08-日志治理]]，MDC+RpcContext；Node 侧 AsyncLocalStorage↔MDC 对照 |
| ⬜ | CAP/BASE | 讲清 Nacos(AP) vs ZooKeeper(CP) 的取舍 | — |
| 🔶 | 负载均衡与网关 | 讲清四层/七层差异与网关职责 | LVS mock 部署 + dgw 网关实跑；audit-server VIP+nginx 架构对照 |
| ⬜ | 分布式 ID（雪花/时钟回拨） | 讲清 workerId 分配与时钟回拨处理 | — |
| ⬜ | 分片与一致性哈希 | 讲清 Codis 分片思路 | 公司用 Codis，本地 Redis 替代 |

## 五、MQ

| 状态 | 知识点 | 验收标准 | 已有抓手 |
|---|---|---|---|
| 🔶 | MQ 三大用途与代价 | 讲清异步/解耦/削峰，以及何时**不该**用 MQ | AI 助手文档说 RabbitMQ 代码实为线程池（agent/04）；audit-server BullMQ 是正面案例 |
| 🔶 | 轮询 vs MQ 量化选型 | 用到达率算空转率/积压（λ×间隔）；说出延迟/速率/拓扑三个独立触发器 | [[异步选型 — 轮询 vs MQ]] + 选型决策图；audit-server 60/s 对照（2026-11-19 已讨论，待代码验证） |
| 🔶 | Kafka 架构 | 讲清 partition 为什么决定并行上限、offset 语义 | [[11-数据存储与分层]] 使用率 Kafka→StarRocks 流 |
| ⬜ | RabbitMQ vs Kafka 选型 | 讲清路由模型 vs 日志模型的差异 | — |
| 🔶 | 消息可靠性 | 设计不丢链路：生产确认+持久化+手动 ack | **audit-server BullMQ 重试+退避已实现（Node 侧）**；Java 侧 confirm/ack 未验证 |
| ⬜ | 顺序消息 | 讲清全局有序 vs 分区有序的代价 | — |
| 🔶 | 积压与死信 | 给出积压排查与死信处理方案 | **audit-server 死信告警方案 + worker 限速 max 60/s**（稳定性手册③，Node 侧） |
| ⬜ | 事务消息 vs 本地消息表 | 对比 RocketMQ 半消息与 outbox | 已有 outbox 基础（事务块） |
| ⬜ | 动手：本地 Kafka 收发 | Podman 起 Kafka，spring-kafka 跑通 producer/consumer | S-kafka-starter 现成代码；Podman 已熟练（毕业项目 M4） |

## 六、Redis

| 状态 | 知识点 | 验收标准 | 已有抓手 |
|---|---|---|---|
| 🔶 | 五大数据结构与选型 | 给场景选对结构（String/Hash/List/Set/ZSet） | 见过热状态/锁用法；audit-server Redis 限流/缓存在用；命令未系统学 |
| ⬜ | 持久化 RDB/AOF | 讲清两者取舍与混合持久化 | — |
| ⬜ | 过期与淘汰策略 | 讲清 allkeys-lru vs volatile-lru 等 | — |
| ⬜ | 单线程模型 | 讲清为什么快、6.0 多线程 IO 改了什么 | **Node 事件循环是现成直觉，这条应该学得最快** |
| ⬜ | 缓存穿透/击穿/雪崩 | 各给一个解法并讲清区别 | — |
| ⬜ | 缓存与 DB 一致性 | 讲清延迟双删/Canal，为什么做不到强一致 | — |
| ⬜ | pipeline/Lua/事务 | 讲清 Lua 的原子性边界，**用 Lua 重写一遍滑动窗口限流** | audit-server RateLimitLock（Node 侧实现；毕业项目 M3） |
| 🔶 | 主从/哨兵/Cluster | 讲清 slot 分片，对比 Codis | 公司 Codis，本地单机 infra-redis:8003 |
| 🔶 | 动手：redis-cli 排查 | 跟工单链观察 key 变化，会用 CLI 查问题 | infra-redis 在跑，命令未练 |

## 主线实战：audit-server → Spring Boot 3 移植（毕业项目）

> **为什么移植而不是新造项目**：领域你已吃透（规则引擎/稳定性/限流全在脑子里），认知负担可以 100% 留给 Java 和 Spring。这是 Node 转 Java 最快的路，也是「Java 为主」最硬的证据——一个能跑、有测试、能讲清每个注解为什么存在的 Java 作品。
> **范围纪律**：简化版移植，不是 1:1 重写。每个 M 的验收 = 可跑 + 测试 + 不看笔记讲清机制。

| 里程碑 | 内容 | 钉死的技能树条目 |
|---|---|---|
| M1 骨架（第 2 周） | Boot 3 + Java 17：actuator /health、优雅关闭、统一异常/响应/校验、logback+MDC | Web 三件套、Boot 启动、MDC；audit-server 稳定性方案直接迁移 |
| M2 数据层 | MyBatis-Plus + Druid + MySQL（工单表结构子集）；@Transactional 准入事务 + 失效复现 | MyBatis 块、事务块、连接池、索引（EXPLAIN 真实表） |
| M3 Redis | RedisTemplate + **Lua 重写 RateLimitLock 滑动窗口**；缓存三件套各写一个防御 | Redis Lua/数据结构/缓存三件套 |
| M4 异步 | Podman 起 Kafka，spring-kafka 移植 BullMQ worker（重试/退避/死信告警）；CompletableFuture 并行出站 | MQ 可靠性/死信、线程池、ThreadLocal 丢失复现 |
| M5 规则引擎（毕业验收） | Java 注解 + 反射移植简化版 @PMeta/@Assertion（3 个算子 + 一条惰性链），注册进 Spring 容器 | 反射与注解、IoC/AOP、两阶段执行——audit-server 含金量最高的部分变成 Java 作品 |

## 当前优先级（2026-11-19 二次修订，Spring Boot 主轴）

0. **快赢批（本周内，每条 ≤ 半天）**：`#{} vs ${}` 找注入点、`@Transactional` 自调用失效复现、ThreadLocal 异步丢失复现。三个实验全是 Spring 机制（代理+线程绑定），直接服务主轴。
1. **毕业项目 M1 骨架（第 2 周起）**：Boot 3 + Java 17 跑起来。前置A 语言核心（集合/泛型/Stream/Maven/JUnit）**在写 M1 时按需补**，不孤立学。
2. **Spring 主轴深化**：Bean 生命周期断点验证、AOP 失效复现、手写 starter（07-L2）、测试切片、Boot 3 vs 2.7 双轨对照——这是 Java 开发的核心身份。
3. **M2 事务 + 索引**：@Transactional/传播行为/MVCC + 333 张真实表练 EXPLAIN。
4. **M3 Redis**：Lua 移植 RateLimitLock（一个作品钉死三条知识点）。
5. **M4 MQ + 并发**：Kafka 收发 + CompletableFuture + 虚拟线程初体验。
6. **M5 规则引擎移植 = 毕业验收**。分布式块（Nacos/Dubbo）跟工作节奏走 07-L3/L4，不抢跑。

> 工作侧并行建议：在 infra 里找第一个 Java 产出——给 network-device-service 补一个单测（605 个 @Test 的现成基建，风险最低），或修一个小 bug。**「Java 为主」从第一个被合并的 Java PR 开始，不是从学完开始。**

## 六大块之外的进行中（不计入上表）

| 主题 | 状态 | 证据 |
|---|---|---|
| Podman/容器化 | 实操中 | MySQL/Nacos/Redis/Grafana 全栈部署，网络 DNS 坑已踩；毕业项目 M4 起 Kafka 复用 |
| 可观测性 | 入门 | Grafana 中文面板+MySQL 数据源；Prometheus/Micrometer 链路待建；M1 的 actuator 是起点 |
| AI 工程 | 深读中 | agent/00-06 代码考证系列；工单提交链路追踪待完成 |
| Node 项目 audit-server | 稳定性改进中 + 移植源 | timeout/health/死信三项（server/ 稳定性手册）；规则引擎 DSL 已读透，M5 移植蓝本 |

## 配图速览（总索引 [[图廊 · archify 图集]]）

**工单 12 步全链路**（[[gongdan-chain.html|交互版]]）
![[gongdan-chain.png]]

**工单状态机**（[[gongdan-state.html|交互版]]）
![[gongdan-state.png]]

**infra 异步方式光谱**（[[async-spectrum.html|交互版]]）
![[async-spectrum.png]]

**轮询 vs MQ 选型决策**（[[poll-vs-mq.html|交互版]]）
![[poll-vs-mq.png]]

**一条条件查询 ✅ 最佳实践**（[[bestpractice-query.html|交互版]]）
![[bestpractice-query.png]]

## 更新日志

| 日期 | 变更 |
|---|---|
| 2026-11-18 | 初版：6 块 52 条。28 条 🔶 均附代码/部署证据；✅ 为 0（从严标准）。依据：infra 本地化、AI 助手代码考证、Grafana 部署、@Timed 切面等学习记录 |
| 2026-11-19 | 修订一：新增块零（Java 并发/JVM，6 条）与 MySQL 索引（3 条）；MQ 消息可靠性/积压死信按 audit-server BullMQ 实践升 🔶；新增「Node 存量映射」表；✅ 须附产出物、验收取向改为复现/排查优先；标注工作向条目与快赢批 |
| 2026-11-19 | 修订二（目标明确：Java 为主、Spring Boot 主轴）：块零拆为前置A 语言核心（6 条，反射与注解按 audit-server 手搓经验升 🔶）+ 前置B 并发与 JVM（+虚拟线程）；Spring 块 +2（Boot 3 差异、Web 工程三件套）成主轴；确立双轨策略（工作 2.7 / 自写 3.x）；新增毕业项目 audit-server→Boot 3 移植 M1–M5；优先级按主轴重排。合计 70 条：31 🔶 / 39 ⬜ |
| 2026-11-19 | 修订三：确立表达纪律（图先于文、数字先于形容、减少文字）；产出首批 archify 图：工单 12 步时序图、工单状态机 lifecycle 图（存 podman/.archify/） |
| 2026-11-19 | 修订四：MQ 块 +1「轮询 vs MQ 量化选型」🔶（三独立触发器：延迟/速率/拓扑；λ×间隔判据；空转率泊松近似）；新增笔记 [[异步选型 — 轮询 vs MQ]]（server/）+ 异步方式光谱图、选型决策图。合计 71 条：32 🔶 / 39 ⬜ |
| 2026-11-19 | 修订五：立场收敛——学项目不审项目：infra 11 篇挑毛病表述改写（12 改「设计取舍与年代背景」）、03/07 点名处修正、工单链图卡片同步「两个当年设计」；⚠️ 语义改为机制易误判点。条目数不变 71 |
| 2026-11-19 | 修订六：三层标注体系——📌 项目事实 / ⚠️ 机制易误判点 / ✅ 最佳实践规范（重点标正确规范+现代替代）；历史约定不当规范教，符合官方默认的写明（如 MBG model/Example 同包）。条目数不变 71 |
| 2026-11-19 | 修订七：✅ 最佳实践具体实例图 +1：一条条件查询的现代规范实现（Query DTO→LambdaQueryWrapper→BaseMapper 分页→VO，12 步），与老 Example 同题对照；图廊§5、03✅行挂链接。条目数不变 71 |
| 2026-11-19 | 修订八：收敛语义澄清——图收敛 = 文件单目录 + 图廊总索引；**笔记在知识点就地内联嵌图**（03 嵌 bestpractice、07-L★ 嵌链+状态机、异步选型嵌决策+光谱、技能树配图速览恢复 5 图）。条目数不变 71 |
| 2026-11-19 | 修订九：思路级优化——前置A 新增「三阶段生成模型」🔶（编译/启动/运行时，统一 Lombok/代理/反射三错误簇）；新笔记 [[框架认知 — 三阶段生成模型]] + architecture 图图廊§6；03§八挂链接。合计 72 项：33 🔶 / 39 ⬜ |
| 2026-11-19 | 修订十：故事版图 +1（一行 selectById(1) 穿三阶段、三个「不可能」+ Node 类比表），认知笔记§0 置顶「懵先读故事」，全景图降为查阅；图廊§7。条目数不变 72 |
| 2026-11-20 | 修订十一：白话标准入纪律（句内无未解释名词 + 生活类比）；03§9.2 六注解表重写为白话+生活类比版。条目数不变 72 |
| 2026-11-20 | 修订十二：@Autowired 故事图 +1（仓库/装零件/排班表，实测 16 个 CvmEvent 实现 + @PostConstruct≈onModuleInit），03§9.4 白话版+嵌图；图廊§8。条目数不变 72 |
| 2026-11-20 | 修订十三：语言升级——类比只用生活场景（不再借 NestJS/Babel/prisma），完整自然句、禁符号速记；autowired 图与 selectbyid 故事图注释/卡片、03§9.2 表与§9.4、认知笔记按新标准重写。条目数不变 72 |
| 2026-11-20 | 修订十四：学习范围入纪律（围绕 2026 仍在使用的服务）；旧服务文档审计（07 新增审计表）：无 ⛔ 主例；02/00 加存活覆盖层、09 扫描例换 server-ops、01/09/12 mailsend 例加 📌、12§2.1 主例换 dns-order（cvm 降历史对照，用户确认）、03§9.4 加存活标注 + dns-order 活对照。条目数不变 72 |
| 2026-11-20 | 修订十五：讲解方法入纪律（不用它怎么做 / 用了之后怎么做 对照 + 差异表）；03§9.4 新增 @Autowired 手工版 vs 框架版对照（含 @Reference Dubbo 依赖实测）。条目数不变 72 |
| 2026-11-20 | 修订十六：对照改图为主——03§9.4 两段手工/框架代码换成对照图 autowired-contrast（左手工/右Spring）；图廊§9；纪律补「代码只作图旁佐证」。条目数不变 72 |
| 2026-11-20 | 修订十七：删教学笔记里的存活元说明与停更服务示例——03§9.4 存活交叉表/段、02 点名覆盖层、00 停更名、09/01/12 mailsend 停更包例、07 审计元表均删；存活分级只留 07 功能性跳过清单。条目数不变 72 |
| 2026-11-20 | 修订十八：全库耐用性+可读性审计 22 篇（04 亲修 9 处 + 四组约 330 处）——删笔记自身元信息/一次性链例/坏引用、prose 符号速记自然化、未解释名词同句译白、补生活类比、密集段拆短；三层标注/图/教学代码/机制计数全保留。条目数不变 72 |
| 2026-11-25 | 修订十九：starter 问答沉淀——04 补 @Value 白话、调用方本地仓库解析/坐标拼路径、spring.factories=自动执行名单（默认不启用点名才启用、非懒加载 ⚠️）、factories 发现编排时序图（图廊§10）；06 补 -pl 单模块构建澄清。条目数不变 72 |
| 2026-11-25 | 修订二十：表达纪律补「回复不得被收尾记账消息盖住：先完整答问、记账放最后或不单独成条」。条目数不变 72 |
| 2026-11-25 | 修订二十一：learning-lab 验证页落地（04 原型 5 题+Tab 缩进编辑手感+判分闭环），spec 存档；04 自检 12 题批改 1对/3半/6错/2待答，薄弱点=factories 唯一区别/总闸≠任务开关/启动级不热生效。条目数不变 72 |
| 2026-11-26 | 修订二十二：05 注册/IP 六轮问答被追加成一堵墙，重排为 §一 一句+§十 五分组（机制/痕迹/隐患/漂移/对照）；立纪律「新增知识进结构化小节或图，禁止往已有段落连续追加成墙」。条目数不变 72 |
| 2026-11-27 | 修订二十三：06 整体优化——推荐路径前置 §3.1、背景/备选后置，ns 表与 profile 机制去重指 05，坏 ASCII 总览图换 2 张 archify 图（deploy/localvsdeploy，图廊 §13/14）；05 自检题按用户要求删除（后续以面经为准），注册/IP 移 13§十。条目数不变 72 |
| 2026-11-30 | 修订二十四：分布式锁条目附**首份动手产出物**——Redis 故障演练（`podman pause infra-redis` 35s）复现 dgw `DgwQueryUuidTask`「lock fail 优雅跳过 + 恢复自愈 + 无脏数据」，并定位真实缺陷：`CodisService.lock:362` getResource() 在内层 catch 外、`mutex:77` tryLock 在 try 外，任务存活靠 Spring `runAndReset` 偶然保住（非设计保证）；产出物 `podman/实验记录-01-Redis故障演练.md`。条目仍 🔶（距 ✅ 差手写锁）。另：07 加状态口径「完成状态以本表为准」+ L0/L1 标已读。条目数不变 72 |
| 2026-11-30 | 修订二十五（更正）：用户指出实验全程由 agent 执行、本人未动手——修订二十四「首份动手产出物」登记错误。实验记录01 降级为 **agent 演示/参考答案**，不计 ✅ 证据；分布式锁条目用户验证未开始。立纪律：**agent 只搭环境/出题/批改，命令必须用户自己敲，产出物必须是用户亲手做的**（同 04-自检批改模式）。条目数不变 72 |
| 2026-11-30 | 修订二十六：删除 04/05 自检批改记录（用户判定无意义）；立纪律：不再自造自检题与批改记录，练习以面经和动手 lab 为准。条目数不变 72 |
| 2026-11-30 | 修订二十七：新增 17-后端运行素养（原误编号15，与既有15-IoT重号，改17）六项素养+lifecycle 图 ops（图廊§15）；修订号因并行会话重号理顺为二十六/二十七。条目数不变 72 |
| 2026-11-30 | 修订二十八：06§二 七行 profile 接线表（IP/namespace UUID）与配置分布表删除，压成「名单+规律+值查 bootstrap 文件」；保留 dev/test 同 MySQL 实操警告。接线值唯一出处在代码，笔记不抄。条目数不变 72 |
| 2026-11-30 | 修订二十九：06§二 dev/test 隔离表+实操警告整段删（用户本地跑 local 栈、不碰内网 dev/test，无适用场景；共享 schema 的持久话题已在 11/12）；钥匙类比同步修剪。条目数不变 72 |
| 2026-11-30 | 修订三十：06 重新定位为「本仓操作手册 runbook·学习权重低」，头部加定位横幅、要点改操作要点；唯一可平移机制（薄包分层 loader.path）抽标✅，其余接线归位 05/17。立纪律：笔记分「可平移知识」与「项目操作手册」两类，后者只供动手查。条目数不变 72 |
| 2026-11-30 | 修订三十一：07 补定位横幅「元文件·课表与进度」，明确编号=稳定ID+阅读检查点、数字≠权重；三类（知识/手册/元）口径写入。不重编号（互链多）。条目数不变 72 |
| 2026-11-30 | 修订三十二：全部笔记标题加分类记号（⭐重点可平移/🔧手册/🧭元导航/📖参考扩展），00 加图例「优先级看记号不看编号」。条目数不变 72 |
| 2026-11-30 | 修订三十三：07 顶部两节（SPMS 分工+先跑再读）135 行压到 20 行——逐篇判定表删（与标题记号/00 重复）、端口表+命令删（唯一出处 06§3.1），保留四层学习法/零依赖落脚点/SPMS 三替代为紧凑元·方法。条目数不变 72 |
| 2026-11-30 | 修订三十四：07 全文扫删无内涵/重复——L0 三张41服务端口/提交表→分级计数+指02（保留三信号判死法）；L1 重复bash→指06§3.1；L3 六环境Nacos地址表（同06已删接线）→指06§二；L7 部署details→指06§一；8.4自检改带什么问题。702→613行。保留读什么/带问题/验收/动手=课表本职。条目数不变 72 |
| 2026-11-30 | 修订三十五：07 L0「读什么+验收」空洞 go-look 清单改为判断法（packaging+main 三类、modules 平铺≠分层、Kotlin 陷阱）+指02；纠正「pom 展示分层」错误前提。条目数不变 72 |
| 2026-11-30 | 修订三十六：纠正「有无 main」判据为「有无 @SpringBootApplication/repackage」——实测 S-Core 库有 6 个调试 main 但 0 注解 0 插件，裸 main 不可靠；02/07 口径同步改正。条目数不变 72 |
| 2026-11-30 | 修订三十七：删 Kotlin 学习内容（03§10 混编节、07 kotlin 测试落脚点/DataConfig.kt），换 Java 替代（dns-order Mockito/agent-client H2）；Kotlin 字样最小化为「入口非 Java」计数陷阱（保 41/42 正确）。条目数不变 72 |
| 2026-11-30 | 修订三十八：立「代码拆解用批注图」纪律；首例 acl-annotated（源码高亮+编号批注卡）嵌入 07 L1、图廊§16。文字信息尽量图化。条目数不变 72 |
| 2026-11-30 | 修订三十九：批注图第二例 ds-annotated（DynamicDataSource+ContextHolder 六批注点）嵌 09§二、图廊§17。条目数不变 72 |
| 2026-11-30 | 修订四十：全库 19 篇并行审校重设计（10 组 agent），7287→6652 行（-635，字数降幅更大）。删自检题/接线值/空洞指针/跨篇重复/判词复述；02 补分级名单修循环指针；14 回归导航、AI 总结保留机制删过程；统一修跨引用（01 appender/VM、09 Druid→Micrometer、07 四层→七类/名单指02、00 17§一/分级口径）；17 接入 00 表+00/05/07 footer、清散文符号与前端对照。条目数不变 72 |
| 2026-11-30 | 修订四十一：代码强关联拆解统一换批注图——新增 job-annotated（04§三）、logmvc-annotated（08§三）、metricjson-annotated（10§六），连同既有 acl/ds 共 5 张；图廊登记§18-20。条目数不变 72 |
| 2026-12-01 | 修订四十二：08 往后逐篇适配批注图，新增 10 张（dubbotrace/mdcwrap/injector/audit/lease/visibility/nacosreg/mqtt/strategy/svcsh），图廊§21-30，累计 15 张；11/14/16/AI 无值得逐行拆的代码块跳过。按源码纠偏：审计无 diff/无清理、强杀 120 次≈240s、Dubbo 过滤器在 S-dubbo-starter；10 漂移行号改类名+方法。条目数不变 72 |
| 2026-12-01 | 修订四十三：07 L1 三件套补齐批注图——新增 aclcfg-annotated（properties+pom：端口/无DB地址/占位符/循环引用开关/单数据源starter/thin-jar），图廊§31，累计 16 张。条目数不变 72 |
| 2026-12-02 | 修订四十四：L1 动手实验完成并批改，三结论回填 07 参考答案；观察2 预期改「无警告也正常」、观察3 改走写接口 create；svc.sh 修 macOS bash3.2 UTF-8 全角括号 unbound（4 处加花括号），坑记 06§3.2。条目数不变 72 |
| 2026-12-02 | 修订四十五：新增 acl 启动全流程动画（52s 1080p 静默中文字幕，HyperFrames faceless-explainer 工作流渲染），嵌 07 动手节 + 图廊§32；抽帧复核无溢出。条目数不变 72 |
| 2026-12-02 | 修订四十六：acl 启动动画改交付**交互 HTML**（单文件零依赖、rAF 统一时间轴可 seek、7 幕 52s、控制条+倍速+#t 深链），07/图廊§32 主链改 html、MP4 降导出；截图复核 7 帧干净。条目数不变 72 |
| 2026-12-02 | 修订四十七：L1 带问题批改+讲解（L1-带问题讲解）：诊断缺「注解=开关组合/自动配置=条件装配」「两段容器+配置先后」两模型；纠 DB 放 Nacos 主因=环境分离非保密；核自研 starter 走 spring.factories、acl 无 bootstrap 靠命令行。07 加入口。条目数不变 72 |
| 2026-12-02 | 修订四十八：L1-带问题讲解 压缩并入 07 L1「带什么问题」（两模型+四题一句答），删独立分支文件，纠 DB 保密错因为环境分离。条目数不变 72 |
| 2026-12-02 | 修订四十九：07 L★ 重排——引言合并、图加 caption 去 👉 行、12 步改三列表格、走法改三 bullet、删重复「为什么加这一层」。条目数不变 72 |
| 2026-12-02 | 修订五十：修 L★ 图嵌入——caption 紧贴嵌入行缺空行致 Obsidian 行内化不展开，补空行恢复块级嵌入（gongdan-chain/state）。条目数不变 72 |
| 2026-12-02 | 修订五十一：修 07 孤立未闭合代码围栏（L1 尾）致后续整篇被吞成代码块；补回 L1 验收标准+记录；全库围栏配对扫描通过。条目数不变 72 |
| 2026-12-02 | 修订五十二：L★ 工单链 3 张批注图（gdapply/gdpoll/gdcallback，图廊§33-35，累计19张）；按源码纠偏表格⑥防重=查DB非Redis、⑦private+this事务失效、⑨15s真实注册点、⑫无鉴权+缺break。条目数不变 72 |
| 2026-12-02 | 修订五十三：工单图扩完整方法体（162/88/36 行）；纠误判——多表写实为编程式事务（startOrder L126/131/135）保原子，非「事务失效」；gdapply 批注/07 表格/图廊同步纠正。条目数不变 72 |
| 2026-12-02 | 修订五十四：批注图右卡改为按左徽章行垂直对齐（load 时测行 y、重叠顺延最小间距），19 张统一注入并重渲，消除「批注堆顶部不对应」。条目数不变 72 |
| 2026-12-02 | 修订五十五：新老对照批注图 newold（acl vs dgw，图廊§36，累计20张）：acl 声明式事务/集中校验=进步，但手动取 username、远程调用包事务内=新缺陷；确立「dgw=整车+缺陷教材、acl/line+starters=风格榜样」分工。条目数不变 72 |
| 2026-12-02 | 修订五十六：L★ 问题清单纠偏——Q3 防重=⑥查DB非Redis锁、Q5 catch 规范改带异常对象、怎么走/表格⑤散文去箭头。条目数不变 72 |
| 2026-12-02 | 修订五十七：refactor-lab 干净参考实现落地（9 文件 518 行，com.learn.workorder，D1–D9 逐条修复+保留15s/tryLock优点；不接真实依赖不碰生产）；12§5.1 对照表已指向。条目数不变 72 |
| 2026-12-02 | 修订五十八：L★ 引言补「为何选老 dgw」分工说明（最全写链+真实缺陷=教材；风格榜样=acl/line+refactor-lab）。条目数不变 72 |
| 2026-12-02 | 修订五十九：L2 配两张批注图（autocfg/autocond，图廊§37-38，累计22张）+四问一句答；核 spring.factories 实 24 个、redis 无条件差异；修长行溢出改 pre-wrap。条目数不变 72 |
| 2026-12-02 | 修订六十：核 redis master/slave——同类型多 Bean 需命名+@Qualifier；业务只用 codisService(包master)，slave 仅探测且 auto.change 默认 false=半legacy；autocond 批注补充。条目数不变 72 |
| 2026-12-02 | 修订六十一：课表开头固化「新老取舍」——老接线📖认得即可不背不练、⭐机制必学（跨时代）、练手 refactor-lab+新一代等价物；纯老接线 drills 降级不占天数。条目数不变 72 |
| 2026-12-02 | 修订六十二：核 2026 新增 starter 三个（melos/operation-view/datasource-stable-r）+2025 out；02 补📌行，荐 melos 骨架/operation-view 分层；均仍 Boot2 factories。条目数不变 72 |
| 2026-12-02 | 修订六十三：精简落地（去重6+现代等价4行、L3 整节删除归05）；L2 主读样板换 S-melos（melos-annotated 图廊§39，累计23张）；04 新增§十一 Java 引用溯源 runbook+手写复制vs骨架vs processor。条目数不变 72 |
| 2026-12-03 | 修订六十四：溯源图 trace-annotated（代码+四步流程对照，1700 宽大幅，图廊§40，累计24张）嵌 04§十一；修 chip 类名撞徽章 .b 的竖条 bug。条目数不变 72 |
| 2026-12-03 | 修订六十五：纠正「melos 无调用方」误判——真实调用方在 S-ServicesCmdb/S-common-ops（FaultMelosDeliveryDispatcher L24/32/71，漏扫模块组所致）；trace 图顶部补真实调用方段、04§十一/图廊§40 同步。条目数不变 72 |
| 2026-12-03 | 修订六十六：澄清 Bean/IoC=承重机制非老架构（Spring6/Boot3 仍核心），老的是载体；✅新方向编译期DI/AOT；04§十一补📌。条目数不变 72 |
| 2026-12-03 | 修订六十七：04 新增§〇系统讲解（从 new 到容器九步因果链：痛点→容器→登记三方式→注入三姿势→接口实现→条件→starter→melos 串链→有无对照），不新开分支。条目数不变 72 |
| 2026-12-03 | 修订六十八：04§〇补 0.10 @Component vs @Configuration（登记类本身 vs 工厂+CGLIB full/lite 单例差异）与 0.11 声明/定义/容器三角色（为什么分离=控制反转）。条目数不变 72 |
| 2026-12-03 | 修订六十九：自动装配链时序图 autoconfig-sequence（archify sequence，七泳道五阶段，构建vs启动/条件闸在登记前/装配=接线；图廊§41，累计25图）嵌 04§〇；面经 Q1-Q6 已判。条目数不变 72 |
| 2026-12-03 | 修订七十：archify 升级 3.2.0→3.3.4；autoconfig-sequence 新版重跑＋trace 动画；24 张注释图统一字号提升(代码12→13/批注12.5→13)重渲染自动裁边；图廊§41 同步。条目数不变 72 |
| 2026-12-03 | 修订七十一：L4.1 Dubbo 四件套批注图 dubbo（9 批注答四问：暴露/只依赖接口/check=false/S-DubboApi 意义；图廊§42，累计26图）嵌 07 L4.1＋四问速答。条目数不变 72 |
| 2026-12-03 | 修订七十二：Dubbo 远程调用链时序图 dubbo-rpc-sequence（五泳道三阶段，trace 动画；图廊§43，累计27图）嵌 07 L4.1；面经 Q7 已判（代理非抽象类）。条目数不变 72 |
| 2026-12-03 | 修订七十三：L4.2/4.3/4.4 三张批注图 dubbospi/dubbofilter/dubboreg（SPI 名字=类名、Filter 环绕+traceId 载体、注册拼名+订阅+弃自研；图廊§44-46，累计30图）嵌 07。条目数不变 72 |
| 2026-12-03 | 修订七十四：Filter 三图改全文无删减（dubbofilter=TraceFilter62行+链组装/洋葱说明；新增 dubboexc102行、dubbometrics62行；图廊§45改+47/48，累计32图）嵌 07 L4.3。条目数不变 72 |
| 2026-12-04 | 修订七十五：07 L4.3 贴三问解答（@Activate 自动点名 / setAttachment 单向一跳载体 / invoker 前后=AOP 环绕而非仅设置清理）；判用户理解半对处。条目数不变 72 |
| 2026-12-04 | 修订七十六：应用户要求删 07 L4.4 注册中心实现（自研已弃用、学习价值低）含 dubboreg 嵌入；图廊§46 移除（dubboreg 资产存档不引用）。条目数不变 72 |
| 2026-12-04 | 修订七十七：一致性清理——图廊编号补口（dubboexc 47→46、dubbometrics 48→47）；核对 07/04/图廊 嵌入与链接无死链、无已删章节残留引用；正文未动。条目数不变 72 |
| 2026-12-04 | 修订七十八：删孤儿资产 33 个（约13.3MB）：被 -annotated 取代的旧 raw png、弃用 dubboreg 两件套、archify 回执 json；均确认无任何活跃 md 引用。条目数不变 72 |
| 2026-12-04 | 修订七十九：L5.1 日志基座批注图 mdcbase（MDC=ThreadLocal map、四编号语义、三段式防串、%X{} 取值+默认；图廊§48，累计33图）嵌 07 L5.1。条目数不变 72 |
| 2026-12-04 | 修订八十：L5.2-5.6 配图——新增 xxljobtrace/logpipe 两图（图廊§49/50，累计35图），5.2/5.3/5.6 复用 logmvc/dubbofilter/audit 既有图嵌入。条目数不变 72 |
| 2026-12-04 | 修订八十一：L5 验收时序图 traceflow-sequence（六泳道：HTTP→A→Dubbo→B 的 T/S_A/C1 流向；图廊§51，累计36图）嵌 07 L5 验收。条目数不变 72 |
| 2026-12-04 | 修订八十二：数据源清单配图——新增 dsroute/dscfg/dsmapper 三图（图廊§52/53/54，累计39图），注入器复用 injector 图；嵌 07 数据源读什么。条目数不变 72 |
| 2026-12-04 | 修订八十三：L7 配图——exchandle（异常全路径/报警分流）+metriccfg（埋点入口）两图（图廊§55/56，累计41图）嵌 07 L7.1/7.2。条目数不变 72 |
| 2026-12-07 | 修订八十四：重做 7.1 异常图——exchandle 改 GD 类体全文+路径链+四类分流表；新增 excalarm EM 全文174行（图廊§55改+57，累计42图）；纠正旧图误标 Kafka 活跃（实为注释停用）、补校验/ThridParty 早退不 log.error 细节。条目数不变 72 |
| 2026-12-07 | 修订八十五：立作图规范（⭐重点+重点速览条+行内 // ← 代码注解+全文无删减+示意标非本仓）写入图廊维护；并回填 exchandle/excalarm 作示范。条目数不变 72 |
| 2026-12-07 | 修订八十六：作图规范加⑤路径/流程类图必带路径链横条（用户反馈路径链更易懂）；查 archify 最新 stable=3.3.5（本机 3.3.4）。条目数不变 72 |
| 2026-12-11 | 修订八十七：archify 升级 3.3.4→3.3.5（官方 archify.zip sha256 与 manifest 一致后替换，旧版备份 /tmp/archify-backup-3.3.4）；核查 infra AI小助手(S-ops-tool-service)未用 langgraph4j/langchain4j/spring-ai，编排为自研 taskgraph(ToolGraphCompiler→GenericToolGraphExecutor→ToolGateway)。条目数不变 72 |
| 2026-12-14 | 修订八十八：修 excalarm 误圈（badge1 从方法签名 L62 移到 isDev 判断行 L63，注记 tag 同步）；立规范⑥高亮须落在实现论断的行。条目数不变 72 |
| 2026-12-14 | 修订八十九：全量审 badge 选中——修 5 处圈签名不圈实现（dsmapper setParameter/getResult、exchandle filterMsgBody、excalarm build/parseMsg 移到实现行）；另修 dsmapper 双文件同行号撞车误置；其余为代表行/概念锚可接受。条目数不变 72 |
| 2026-12-14 | 修订九十：立规范⑦混合版（伪代码上下文+真实关键行）；excalarm 改混合版 174→33 行治臃肿；07/图廊描述同步。条目数不变 72 |
| 2026-12-14 | 修订九十一：立规范⑧三级定位（核心≤3-4 ⭐强高亮/次级编号无高亮/上下文灰）；excalarm 降 11 处为次级、核心留 L147/148/201，治「全屏重点」。条目数不变 72 |
| 2026-12-14 | 修订九十二：规范⑦改中和版（真实骨架+同型连跑省略标范围，控制流零失真，弃 prose 伪代码）；excalarm 174→87 行中和版重渲染；07/图廊同步。条目数不变 72 |
| 2026-12-14 | 修订九十三：修 metriccfg 圈签名——badge4 移 L29 @Bean("metricRestTemplate")(独立命名=隔离)、badge2 移 L24 @Bean；签名行不承载「专用/隔离/Bean」论断。条目数不变 72 |
| 2026-12-14 | 修订九十四：立规范⑨防复发 gate（内容锚定+签名探测器+文件行号定位）；签名扫描修 ds/mdcwrap/metricjson 三处圈签名；melos/trace/acl 属参数注入/入口论断保留；mqtt 源待复核。条目数不变 72 |
| 2026-12-14 | 修订九十五：7.1 标签改「基线必会·非亮点」＋定位澄清（非日志核心；Spring 基线非亮点；亮点在决策与别处），纠原「核心」过度宣称。条目数不变 72 |
| 2026-12-14 | 修订九十六：标题防误导整理——07 4.2 去「最高级」改标准扩展点；12 2.1/2.5/2.8 超级形容词改相对；07/12 加「标记语义」条（★/✅/核心≠业界新颖/卖点）。核对 09 核心机制/16 先进目录/12 3.6 审计属实保留。条目数不变 72 |
| 2026-12-14 | 修订九十七：指标上报链路 ASCII 改时序图 metricpipe-sequence（7泳道4阶段+可见性断言回读；图廊§58，累计43图）嵌 10；dataflow 版因布局 gate 不过弃用改 sequence。条目数不变 72 |
| 2026-12-14 | 修订九十八：metricpipe-sequence 改 animation=none（trace 在交互 HTML 加载时 t=0 隐藏激活柱/消息，致「柱子没了」）；静态全量渲染，重 finalize+截图。条目数不变 72 |
| 2026-12-14 | 修订九十九：纠 metricpipe 误标 PostgreSQL→MySQL 5.7(STABLE 库)；metrics.sql 头注明 MySQL5.7、表名反引号；PG 仅 ops-tool pgvector RAG 用，勿混。条目数不变 72 |
| 2026-12-15 | 修订一百：纠 10§四 outbox 注释-代码错配——原把 enqueue javadoc+签名配了无关且过时的逐行 claim 循环；现补 enqueue 真实体(幂等 insertOutbox/DuplicateKey 回查)、投递另列 publishOutbox 真实 batch-claim+回查(:153/167-189)、加⚠️注释措辞略宽提示；行号 33→35。条目数不变 72 |
| 2026-12-15 | 修订一百零一：立规范⑩「设计/机制代码一律作图，不留纯代码块」；首例把 10§四 outbox 两段纯 java 转批注图 outbox-annotated（中和版真实骨架＋三级定位⭐核心4=L44/L47/L177/L186＋内容锚定＋行内注解），嵌 10§四、图廊§59（累计44图）。修 .ic 按徽章号建键+CSS 定义两处 bug。条目数不变 72 |
| 2026-12-16 | 修订一百零二：重写 10§3.1 两阶段采集消歧——补搬家装箱单类比、点明页与清单是两条独立 Dubbo 消息互不等待顺序不保证（故清单可先到/零柜只发清单）、接收端只归档不认完整+靠 getResourceSnapshotReportStatus 比对缺失页再补传、加3页丢页2小例子。条目数不变 72 |
| 2026-12-16 | 修订一百零三：应要求改用 SVG 说明两阶段——手写 twophase-sequence.svg 时序（页2丢失/清单先到/比对缺失/补传/3+哈希✔才推进+三底注），嵌 10§3.1、图廊§60（累计45图）；修标题溢出与混入英文 likewise。条目数不变 72 |
| 2026-12-16 | 修订一百零四：嫌手绘 SVG 丑→用 archify sequence 重画 twophase 浅色美化版（三泳道+三段带+激活柱+语义配色+三卡片，showcase 全 gate 过，repo 证据 c574641e）；导出 light SVG+静态 PNG，文档/图廊改嵌 PNG（导出 SVG 带 trace 动画不宜 Obsidian 静态嵌），SVG/HTML 作交互交付。条目数不变 72 |
| 2026-12-17 | 修订一百零五：答§3.2 幂等键推导问（是=业务身份哈希）——回源 MetricJson.key/hash/sha256+canonical+semantic 与 insertImmutableReceiveRecord 锁行比对；补推导链文字＋archify 浅色时序 idem-sequence（撞唯一键→锁行→比对 body_hash 同复用异拒绝），嵌 10§3.2、图廊§61（累计46图）。条目数不变 72 |
| 2026-12-17 | 修订一百零六：立亮白底偏好⑪——用户喜亮/白；把 idem/twophase 两图 SVG 画布 #f4f5f7→#ffffff 并重截 PNG（纯白底），后续新图默认白底。条目数不变 72 |
| 2026-12-17 | 修订一百零七：答§3.2「体会不到用处」——补反例（无幂等/UUID 键→重试落两条→容量和翻倍且无声；内容键→复用只一条）＋第二层用处（同身份异内容=真bug，静默覆盖潜伏 vs 比对拒绝即时报警）＋发票报销类比，嵌 10§3.2。条目数不变 72 |
| 2026-12-21 | 修订一百零八：答§3.2 幂等多次 DB 损耗问——回源数语句（每页约3次 receive_record 交互：findByKey/insertIfAbsent/findByKeyForUpdate，全唯一索引点查）；补成本账（低且大部分必要：写+唯一约束=去重、回读+锁=并发拒绝保证因 MySQL5.7 无 RETURNING；前置闸门可省~1ms 不值；缓存/bloom/存储过程不划算），嵌 10§3.2。条目数不变 72 |
| 2026-12-21 | 修订一百零九：答 semantic 词义——=语义内容，MetricJson.semantic 只删 reportId/partNo/partCount/payloadHash/pageHash 五包装字段留业务事实；补精确清单进 10§3.2（剥包装使重传/重新分片 body_hash 稳定）。条目数不变 72 |
| 2026-12-21 | 修订一百一十：立回复规范——回复只给答案（结论+讲解+类比+必要图），过程性叙述（回源/作图/改文档/记日志/请刷新）不进正文，记录静默完成；写入维护规则。条目数不变 72 |
| 2026-12-21 | 修订一百一十一：答 semantic 是否领域词——立词汇三层（行业术语/通用CS形容修饰词/本仓私有命名）入 01§十二；semantic 词=通用CS词(语义 vs 语法)、用法=本仓方法名非行业模式；非我省略。条目数不变 72 |
| 2026-12-22 | 修订一百一十二：立全局回复规范 ~/.dsh/AGENTS.md（正文只给答案、推理压最短、过程叙述不进正文）；答 hash 算/存之分（body_hash 算一次存列、比对读列不重算；payload 校验才运行时 SHA2）；新增 11§九 索引（字典类比/B+树 vs 红黑树表/InnoDB 聚簇+回表/本仓唯一索引/7 条设计法）＋ index-btree 白底图（图廊§62，累计47图）。条目数不变 72 |
| 2026-12-22 | 修订一百一十三：答 absent 词义/半插与受影响行数 1；应要求给 outbox 代码图补数据流转图 outbox-flow（四泳道三阶段：落箱查→严格插→撞键兜底／领取租约→回查／投递→只改行状态），嵌 10§四 并加三问"为什么"（先查再插/insertOutbox 分片写入器/行数 1），图廊§63（累计48图）。条目数不变 72 |
| 2026-12-22 | 修订一百一十四：全局规范补"不用生僻词"（收讫/回执/入场券等），visibility 批注图重写为白话；答 TreeMap/Flink-ES 深入必要性/BigDecimal compareTo vs 规定小数位/行存 vs 列存/索引是独立小表/as-of SQL 拆解与快照空间；10§五 纠 xxl-job 装配错链接并区分 processJobs 与 publishOutbox 两个 handler；§九 加 metriccfg-map 白底名词图＋12 条名词白话解释（图廊§64，累计49图）。条目数不变 72 |
| 2026-12-22 | 修订一百一十五：§十 ASCII 总图换成白底白话全链路时序（六泳道四阶段：采集归档幂等／抢任务+同事务 outbox+投递／回读核对再标发布／按时间选版本），替换 §一 旧灰底图，去“可见性断言”等生僻词；图廊§58 重写（累计49图）。条目数不变 72 |
| 2026-12-22 | 修订一百一十六：07 课表开篇重排——先一句话说"这是什么/怎么用"，再讲三层读法(⭐必学/✅✅本仓规范/📖认得)，标记说明与上下篇导航降为脚注，SPMS 分工改为"先用干净样本学纪律、再回 infra 看变形"。条目数不变 72 |
| 2026-12-22 | 修订一百一十七：收口进度散落——07 删状态列改为「阅读路线」(📖/⬜)，L0-L8 按实际标📖、L★⬜；技能树声明为唯一"会做"进度源并说明两处口径；删 07 失效注释（预习插入点指已删节、状态口径重复）。条目数不变 72 |
| 2026-12-22 | 修订一百一十八：07 整体重写 575→394 行——每层统一为「目标/读什么(图优先)/问答/过关」四段，删辩护散文、空记录框、重复交叉引用；问答由勾选框改为直接给答案；L★ 标 ⬜ 下一步；当前位置与两仓分工收为顶部三行。条目数不变 72 |
| 2026-12-22 | 修订一百一十九：L★ 开读前纠图——gongdan-chain 重画为白底五泳道版，纠正事实错误（旧图把⑥防重复提交画成 Redis tryLock；实为查 DB 该域名未完工单 execOrderMutex，Redis tryLock 是执行侧按 orderId 锁），⑩ 问 LVS 改指外部道、⑪ 回写改指库；图廊§65（累计50图）。条目数不变 72 |
| 2026-12-22 | 修订一百二十：纠 gongdan-chain ⑤⑥ 序号与时间顺序不一致（防重查库在调倚天之前，应为⑤防重⑥起流程），07 L★ 表格同步；过关标准补"按时间顺序讲"。条目数不变 72 |
| 2026-12-22 | 修订一百二十一：aclcfg 批注图 6→4 条——删凑数的"循环引用开关/只引一个 starter"（含代码行），保留 DB 地址在 Nacos、占位符、loader.path、thin-jar 四条有用结论；高度减半，标题改为问句式。条目数不变 72 |
| 2026-12-22 | 修订一百二十二：07 定位改为纯架构解析（338 行）——删目标/时长/动手/问答/过关全部教学包装，每层＝定位一句＋组成部件＋接线方式；图按先流程后代码重排；L8 补 outbox-flow/idem/index-btree 三图；问答与过关留复习篇、标签绑段落。条目数不变 72 |
| 2026-12-22 | 修订一百二十三：07 扫尾——L★ 表格补回②取操作人（12 步对齐图）；gdapply 批注图重做为中和版（170→83 行，同型校验/setter 折叠为⋯，7 徽章全落实现行，新增"查完到写之间有空隙"批注）；gdpoll/gdcallback/newold 三张 CSS 变量改白底重截。条目数不变 72 |
| 2026-12-22 | 修订一百二十四：用户判定事务回滚机制是重点——纠技能树"ACID 与实现原理"抓手（原写 Prometheus 选型讨论，无关），改为 01 四·五 事务条目＋dgw 编程式事务图；验收标准补"回滚被打断为什么能接着撤"（undo 持久/隔离不可见/提交标记原子）；@Transactional 失效标⭐面试高频。条目数不变 72 |
| 2026-12-22 | 修订一百二十五：新建 18-改进专题（用户提议"缺陷前因后果+精进"）——每切片六段"在哪/当年为什么/真实代价/改法/改法的代价/原则"，按链路位置排；写切片 1 工单防重竞态做样板（三方案对比表、锁期限 tradeoff 对照 10§五、"判断和写入间有远程调用则判断不可信"）；列 7 个待写切片；挂到 00/07/12。条目数不变 72 |
| 2026-12-22 | 修订一百二十六：立规范⑬"批注图只精读架构亮点"——gdapply 重做：⭐ 仅留 startOrder 事务四件（开/写三表/提交/回滚补偿倚天），取操作人/手写校验/查表防重三方法灰显折叠至骨架（170→60 行）；判断标准＝通用决策 vs 历史巧合；缺陷代价进 18、缺陷代码不进图。条目数不变 72 |
| 2026-12-22 | 修订一百二十七：gdapply 按用户"妥协可删"——上游三方法（取操作人/手写校验/查表防重）整段删除只留一行路标，图只剩 startOrder 事务四件（170→45 行，高度减半）；修徽章①行号 126→127（源码 L126 为空行，getTransaction 实在 L127）。条目数不变 72 |
| 2026-12-22 | 修订一百二十八：批注图全量按规范⑬整治——盘点 38 张，9 张超长（>30 行）折叠+定⭐：gdapply/dsroute 重做（87→26 行、11→4 批注，路由三件）；dubbofilter/dubboexc/dubbometrics/gdpoll/exchandle/mdcbase/xxljobtrace/dscfg 机械折叠并标 ⭐≤4、次要灰显；多文件图按文件段插标记（行号重叠坑）。PNG 全部重截。条目数不变 72 |
| 2026-12-22 | 修订一百二十九：gdpoll 重做为"四个动作"版（锁→扫→推→回滚，88→19 行）；发现 LoadBalanceApplyServiceImpl 自 11 月后顶部增 44 行致行号漂移（register 2749→2793、queryUuidResultTask 1973→2017、trigger 2008→2052、rollback 2012→2056），全部按内容重定位；复核 gdapply/gdcallback 未漂。教训：徽章行号每次出图前按内容 assert，不信任旧行号。条目数不变 72 |
| 2026-12-23 | 修订一百三十：修 13 张批注图断链——重截脚本把 PNG 写成不带 -annotated 的名字，文档嵌入失效、Obsidian 显示缓存旧图（用户发现 gdpoll 未变）；复制回正确名 + 16 张历史遗留 PNG 重截；全库 76 嵌入审计 0 缺 0 旧；立规范⑭出图后校验嵌入。条目数不变 72 |
| 2026-12-28 | 修订一百三十一：应要求画 starter 整体设计——architecture 自动/grid 布局在 13 节点跨边界连线下反复触发布局门禁，改用 workflow 三泳道×三阶段一次成图；starter-design 嵌 07 L2 顶部、图廊§66（累计51图）。条目数不变 72 |
| 2026-12-28 | 修订一百三十二：archify 升 3.4.0（新 draft/build 三步流程，自动挖证据）；答 starter vs antd 类比（工具 vs 前台打印机）、AI 时代 starter 边界（连接层 starter 化、智能层留业务）；用 draft 挖 S-redis-starter 证据后出 redis-starter 图（待用户确认，未入文档；累计 51 图入廊）。条目数不变 72 |
| 2026-12-29 | 修订一百三十三：exchandle 批注图白底重做——11 条砍到 5 条（⑬：校验三分支同型折叠、⑧⑨⑩⑪ 删），新增"分流闸"段进 07 L7 §7.1；沉淀白底批注模板 `/tmp/annotated-light.py`，同批 4 张暗底（dubbofilter/dubboexc/dubbometrics/dscfg）待翻 | 条目数不变 72 |
| 2026-12-31 | 修订一百三十四：excalarm 批注图白底重做——15 条砍到 10 条，⭐ 收到 ③ 责任人 / ⑨ Dchat 两条；源码行号按内容 assert 后重排（L63/69/72/77/88/141/147/148/186/201）；图廊§57 同步；`scripts/shot-annotated.js` 因 package.json type=module 改名 .cjs | 条目数不变 72 |

## 相关笔记

- [[07-技术TODO]]（infra 阅读课表） · [[00-总览与学习地图]] · [[10-指标上报链路]] · [[11-数据存储与分层]]
- [[audit-server 稳定性改进手册]] · [[audit-server 规则引擎解读 — 自研 DSL 解释器]] · [[服务器稳定性 — 超时、水位、探针与流量调度]] · [[异步选型 — 轮询 vs MQ]] · [[图廊 · archify 图集]]