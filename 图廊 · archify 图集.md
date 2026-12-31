# 图廊 · archify 图集

> 🧭 用法：PNG 是笔记内联预览；点 HTML 链接在 **Obsidian 内部**打开交互版（缩放 / 切主题 / 导出 / 路径高亮）。
> 📌 **收敛约定**：图**文件**收敛在 `assets/archify/` 单目录，本篇是**总索引**（全量嵌图）；各知识点笔记**在对应小节就地内联嵌相关图**（PNG 与交互版链接）。新图三步：先把文件放进目录，再在本篇加小节，最后在对应知识点笔记里嵌图。
> 依赖插件：**HTML Reader Plus 1.0.22**。它忠实渲染并执行 HTML 内脚本——只打开可信文件（本目录全部为 archify 自产）。
> ⚠️ 该插件不支持 `![[xxx.html]]` 内联交互嵌入（上游就没有此能力），所以采用「PNG 内联加 HTML 点击打开」组合。

## 1. 工单 12 步全链路（sequence）

![[gongdan-chain.png]]

👉 交互版：[[gongdan-chain.html]] · 来源：[[07-技术TODO]] L★ · 技能树 M4 蓝本

## 2. 工单状态机（lifecycle）

![[gongdan-state.png]]

👉 交互版：[[gongdan-state.html]] · operating 状态的自环表示自愈；⚠️ CAS（比较并交换：值没变才写回）写回部分仍是待验证的预测

## 3. 异步方式光谱（architecture）

![[async-spectrum.png]]

👉 交互版：[[async-spectrum.html]] · infra 5 种异步机制 · 指标链路是「先拉后推」的接力 · 详见 [[异步选型 — 轮询 vs MQ]]

## 4. 轮询 vs MQ 选型决策（workflow）

![[poll-vs-mq.png]]

👉 交互版：[[poll-vs-mq.html]] · 三个独立触发器：延迟 / 速率 / 拓扑 · 详见 [[异步选型 — 轮询 vs MQ]]

## 5. 一条条件查询：✅ 最佳实践实现（sequence）

![[bestpractice-query.png]]

👉 交互版：[[bestpractice-query.html]] · 与 infra 老 Example 路径同题对照（[[03-POJO 与 DAO 层]]§五）· ✅ 规范清单与对照数字在图卡片

## 6. 三阶段生成模型（architecture）

![[three-phase-model.png]]

👉 交互版：[[three-phase-model.html]] · 编译期/启动期/运行时三块 · 纠正 03 自检的三类错误 · 详解 [[框架认知 — 三阶段生成模型]] · **懵的话先读 §7 故事版**

## 7. 一行 selectById(1) 故事版（sequence）

![[selectbyid-story.png]]

👉 交互版：[[selectbyid-story.html]] · 一行代码穿过三阶段 · 卡片里有三个「不可能」与生活类比 · 认知笔记§0 置顶

## 8. @Autowired List<T>：仓库、装零件、排班表（sequence）

![[autowired-list-story.png]]

👉 交互版：[[autowired-list-story.html]] · 16 个 CvmEvent 实现的全旅程：先全部注册进 Spring 容器，@Autowired 一次全拿，toMap 排成「排班表」，运行时按类型查 · 白话三句在卡片

## 9. 不用 vs 用了 @Autowired（architecture 对照）

![[autowired-contrast.png]]

👉 交互版：[[autowired-contrast.html]] · 左边是手工装配（你当管理员），右边是 Spring 装配（你只写领料单）· 差异表与验证在卡片

## 10. spring.factories：发现与编排（sequence）

![[factories.png]]

👉 交互版：[[factories.html]] · ① 扫类路径收清单 ② 过滤排序后注册 · 三问三答与实测数字在卡片

## 11. Bootstrap 父子容器：为什么顺序不能反（workflow）

![[bootstrap.png]]

交互版 [[bootstrap.html]]；出处 [[05-服务是怎么启动的]] §二。主路径=父拉配置→子建 Bean；红色虚线泳道=反证（nacos 地址写 application.properties 会失败）。

## 12. 启动时序：③ 收尾挂在 ② refresh 尾部（sequence）

![[startuptail.png]]

交互版 [[startuptail.html]]；出处 [[05-服务是怎么启动的]] §五。③=步骤5+6（Dubbo 导出+Discovery 注册），嵌套在 ② refresh 尾部。

## 13. 线上部署主路径：build.sh 到 java 进程（workflow）

![[deploy.png]]

交互版 [[deploy.html]]；出处 [[06-启动与部署]] §一。前两步在构建机（build.sh/assembly），后两步在服务器（上传解压/control.sh）。

## 14. 本地开发 vs 线上部署：路不同，终点相同（workflow）

![[localvsdeploy.png]]

交互版 [[localvsdeploy.html]]；出处 [[06-启动与部署]] §五。三处不同：编译方式/启动入口/Nacos 地址；拉配置建容器完全相同（见 05）。

## 15. 后端服务生命周期：启动到优雅关闭（lifecycle）

![[ops.png]]

交互版 [[ops.html]]；出处 [[17-后端运行素养]]。主路径五态+三失败出口；卡片=负担根因/优雅关闭顺序/本仓差距。

## 16. 批注拆解 · AclApplication 20 行入口（annotated code）

![[acl-annotated.png]]

交互版 [[acl-annotated.html]]；出处 [[07-技术TODO]] L1。左源码高亮+编号，右逐条批注卡。

## 17. 批注拆解 · 动态数据源路由（annotated code）

![[ds-annotated.png]]

交互版 [[ds-annotated.html]]；出处 [[09-Dao 与 Entity 设计]]§二。拿连接那一刻才决定走哪个库。

## 18. 批注拆解 · JobAutoConfig（annotated code）

![[job-annotated.png]]

starter 装配类：有任务才装配（ConditionalOnBean）、环境白名单（Profile）、生命周期托管、端口自愈、静默建目录。交互版 [[job-annotated.html]]；机制 [[04-starter 是什么]]§三/§六。

## 19. 批注拆解 · LogMvcTraceFilter（annotated code）

![[logmvc-annotated.png]]

HTTP 入口 traceId：继承或生成、spanid 记上游 cspanid、回写响应头、用完即清。交互版 [[logmvc-annotated.html]]；机制 [[08-日志治理]]§一/§三。

## 20. 批注拆解 · MetricJson（annotated code）

![[metricjson-annotated.png]]

内容幂等键：字段排序、留显式 null、新增空字段忽略、sha256 摘要、去运输字段。交互版 [[metricjson-annotated.html]]；机制 [[10-指标上报链路]]§六/§三。

## 21. 批注拆解 · dubbotrace（annotated code）

![[dubbotrace-annotated.png]]

LogDubboTraceFilter：双侧 @Activate、attachment 传 traceId/cspanid、提供方记 spanid、用完清。交互版 [[dubbotrace-annotated.html]]；机制 [[08-日志治理]]§三。

## 22. 批注拆解 · mdcwrap（annotated code）

![[mdcwrap-annotated.png]]

MdcTaskDecorator：提交时抓 MDC 快照、工人线程装回、finally 清（对比 getMdcTread 无 finally）。交互版 [[mdcwrap-annotated.html]]；机制 [[08-日志治理]]§四。

## 23. 批注拆解 · injector（annotated code）

![[injector-annotated.png]]

ExtLogicSqlInjector+MysqlInsertAllBatch：保留官方方法再注入批量插入、foreach 多值 INSERT。交互版 [[injector-annotated.html]]；机制 [[09-Dao 与 Entity 设计]]§四。

## 24. 批注拆解 · audit（annotated code）

![[audit-annotated.png]]

DataChangeLogInterceptor：ThreadLocal 存操作人、守 Executor.update、整条 SQL 还原、Kafka 主路 MySQL 兜底。交互版 [[audit-annotated.html]]；机制 [[09-Dao 与 Entity 设计]]§六。

## 25. 批注拆解 · lease（annotated code）

![[lease-annotated.png]]

任务租约+CAS：条件 UPDATE 抢锁、受影响行数裁决、fencing 防旧持有者、LeaseLost 静默退出。交互版 [[lease-annotated.html]]；机制 [[10-指标上报链路]]§五。

## 26. 批注拆解 · visibility（annotated code）

![[visibility-annotated.png]]

发布前可见性断言：broker ack 不算数、ES 回查、不完整不算、等值恢复刻度、SQL 权威。交互版 [[visibility-annotated.html]]；机制 [[10-指标上报链路]]§七。

## 27. 批注拆解 · nacosreg（annotated code）

![[nacosreg-annotated.png]]

NacosRegistry：FailbackRegistry 重试底座、URL 翻译实例、先拉后推、订阅去重、默认临时实例。交互版 [[nacosreg-annotated.html]]；机制 [[13-Nacos 面试题设计与评分卡]]§六/§十。

## 28. 批注拆解 · mqtt（annotated code）

![[mqtt-annotated.png]]

ReportEventListener：try-with-resources 启动即断、AtomicLong 沉默看门狗、断线不重订阅。交互版 [[mqtt-annotated.html]]；机制 [[15-IoT与设备数据采集]]§五。

## 29. 批注拆解 · strategy（annotated code）

![[strategy-annotated.png]]

策略+注册表：List 自动收集、toMap merge 防撞名、按类型挑实现、加类型只加一个 Bean。交互版 [[strategy-annotated.html]]；机制 [[12-设计模式、最佳实践与设计缺陷]]§2.1。

## 30. 批注拆解 · svcsh（annotated code）

![[svcsh-annotated.png]]

shutdown.sh+startup.sh：kill 通知、2s×200 轮询、120 次(约240s)强杀、只保证进程死不保证排空。交互版 [[svcsh-annotated.html]]；机制 [[17-后端运行素养]]§一。

## 31. 批注拆解 · acl 配置（四条：DB 地址在 Nacos / 占位符 / loader.path / thin-jar）

![[aclcfg-annotated.png]]

端口在这 DB 地址不在、占位符复用、循环引用开关历史妥协、单一数据源 starter、ZIP layout+thin-jar。交互版 [[aclcfg-annotated.html]]；机制 [[07-技术TODO]] L1 / [[02-模块地图]]。

## 32. 动画 · acl 启动全流程（52s 交互 HTML）

**交互版 [[acl-startup-flow.html]]**（单文件零依赖，浏览器打开；播放/暂停/拖进度/7 跳幕/倍速，`#t=秒` 深链）。导出备份 ![[acl-startup-flow.mp4]]。

7 场景：开店宣言→Nacos 拉配置(15–38 行)→Bean/Tomcat(84/345)→Dubbo check=false 登记(79–82)→读接口不查身份→写门禁只看头→「配置先于一切；校验推迟到调用」。1080p30 静默中文字幕；项目在 assets/video/acl-flow/；配套 [[L1-动手-acl启动]]。

## 33. 批注拆解 · gdapply（annotated code）

![[gdapply-annotated.png]]

提交侧：取 username/手写校验/查DB防重(非Redis)/连写3表/编程式事务保原子/L134丢栈。交互版 [[gdapply-annotated.html]]；机制 [[07-技术TODO]] L★。

## 34. 批注拆解 · gdpoll（annotated code）

![[gdpoll-annotated.png]]

接管侧：15s注册/tryLock单实例/扫operating/查LVS get_status/回写suc-fail/推倚天/失败回滚。交互版 [[gdpoll-annotated.html]]；机制 [[07-技术TODO]] L★。

## 35. 批注拆解 · gdcallback（annotated code）

![[gdcallback-annotated.png]]

回调：无鉴权内网信任/委托抽象服务/TASK_AGREE缺break落default/上层catch不吞栈。交互版 [[gdcallback-annotated.html]]；机制 [[07-技术TODO]] L★。

## 36. 批注拆解 · newold（新老对照 acl vs dgw）

![[newold-annotated.png]]

acl 声明式事务/集中校验是进步；但仍手动取 username、远程调用包事务内（新缺陷）。交互版 [[newold-annotated.html]]；机制 [[07-技术TODO]] L★ / [[12-设计模式、最佳实践与设计缺陷]]。

## 37. 批注拆解 · autocfg（自动装配入口）

![[autocfg-annotated.png]]

spring.factories 被 SpringFactoriesLoader 读→@Configuration→Bean；@ConditionalOnBean 闸门；Boot3.0 改 imports。交互版 [[autocfg-annotated.html]]；机制 [[07-技术TODO]] L2。

## 38. 批注拆解 · autocond（条件装配与 starter 差异）

![[autocond-annotated.png]]

OnMissingBean 退让 vs redis 无条件对照；spring.factories 实 24 个。交互版 [[autocond-annotated.html]]；机制 [[07-技术TODO]] L2。

## 39. 批注拆解 · melos（2026 最新干净 starter 样板）

![[melos-annotated.png]]

接口→实现绑定点=@Bean 返回点（溯源钥匙）；ConditionalOnMissingBean 退让；构造器注入+final+单测。交互版 [[melos-annotated.html]]；机制 [[07-技术TODO]] L2。

## 40. 批注拆解 · trace（Java 引用溯源：代码+流程）

![[trace-annotated.png]]

编译期 import 显式 vs 运行期接线隐蔽；含真实调用方 S-common-ops FaultMelosDeliveryDispatcher；四步溯源（绑定点→清单→IDE→运行期）对应真实行。交互版 [[trace-annotated.html]]；机制 [[04-starter 是什么]]§十一。

## 41. 时序 · autoconfig-sequence（自动装配链：构建期 vs 启动期）

![[autoconfig-sequence.png]]

七泳道五阶段：构建只放 jar；启动读清单→解析→条件闸→登记→实例化→注入。条件闸在登记前、装配=接线。交互版 [[autoconfig-sequence.html]]（3.3.4 重跑＋trace 动画）；机制 [[04-starter 是什么]]§〇。

## 42. 批注 · dubbo（Dubbo 四件套：暴露/引用/契约/starter）

![[dubbo.png]]

九批注答四问：@DubboService 注册暴露、消费方只依赖接口、check=false 解顺序耦合、S-DubboApi 契约 jar；org.apache 现代包名、registry-nacos。源码 dubbo-annotated.html；机制 [[07-技术TODO]]L4.1。

## 43. 时序 · dubbo-rpc-sequence（Dubbo 远程调用链）

![[dubbo-rpc-sequence.png]]

五泳道三阶段：启动登记/注入代理；调用打包/序列化/Netty 发送；提供方反序列化→按接口名找 impl 反射→回传。接口名贯穿三处。交互版 [[dubbo-rpc-sequence.html]]；机制 [[07-技术TODO]]L4。

## 44. 批注 · dubbospi（Dubbo SPI）

![[dubbospi.png]]

名字=类名 按名加载；对比 Java SPI 全加载；RegistryFactory 也走 SPI。 源码 dubbospi-annotated.html；机制 [[07-技术TODO]]L4。

## 45. 批注 · dubbofilter（Filter 链+隐式传参）

![[dubbofilter.png]]

@Activate 自动激活；setAttachment=traceId 跨服务载体；invoker.invoke=AOP 环绕枢纽；MDC.clear 防串。 源码 dubbofilter-annotated.html；机制 [[07-技术TODO]]L4。

## 46. 批注 · dubboexc（ExceptionFilter 全文）

![[dubboexc.png]]

仅提供方侧；异常分类 ladder（checked/签名/同jar/JDK/com.didi/Rpc 直返）其余包 RuntimeException 回传；catch-all 兜底。全文102行。源码 dubboexc-annotated.html。

## 47. 批注 · dubbometrics（MetricsFilter 全文）

![[dubbometrics.png]]

仅提供方侧；startTime+finally 环绕计时；消费方 IP/应用标签；异常计数+响应时间 timer。全文62行。源码 dubbometrics-annotated.html。

## 48. 批注 · mdcbase（日志基座 MDC+LogUtils）

![[mdcbase.png]]

MDC=ThreadLocal map；traceid 全链/spanid 单模块/cspanid 父子桥/DL_TAG 事件标签；put→log→remove 防串；%X{KEY} 读当前线程 MDC、:- 为默认。源码 mdcbase-annotated.html；机制 [[07-技术TODO]]L5.1。

## 49. 批注 · xxljobtrace（定时任务 traceId）

![[xxljobtrace.png]]

无 HTTP 上游→@Around 切面在 task.execute 前自生成 traceId/spanid；proceed 放行；clear 防线程池串。全文32行。源码 xxljobtrace-annotated.html。

## 50. 批注 · logpipe（落盘与采集）

![[logpipe.png]]

AsyncAppender 异步；discardingThreshold=0 平时不丢、neverBlock=true 过载不拖业务；filebeat→logstash(grok/date)→ES。凭证略。源码 logpipe-annotated.html。

## 51. 时序 · traceflow-sequence（traceId/spanid 全程流向）

![[traceflow-sequence.png]]

六泳道三阶段：HTTP 入口建链(T,S_A)；A 生成 C1 经 attachment 过网络；B 读回 C1 当 spanid→父子串上；回传+clear。答「为何 B.spanid=A.cspanid」。交互版 [[traceflow-sequence.html]]。

## 52. 批注 · dsroute（动态数据源路由）

![[dsroute.png]]

拿连接那一刻定库：AbstractRoutingDataSource 问 ThreadLocal<Deque> 栈顶；切面压栈/弹栈支持嵌套；@Order(-9) 先于事务。源码 dsroute-annotated.html。

## 53. 批注 · dscfg（数据源装配）

![[dscfg.png]]

@Primary 让 DynamicDataSource 默认注入；路由表 key→真实池+默认兜底；@MapperScan+@ConditionalOnBean/MissingBean 装配。源码 dscfg-annotated.html。

## 54. 批注 · dsmapper（ExtBaseMapper+TypeHandler）

![[dsmapper.png]]

基接口继承 MyBatis-Plus CRUD+批量插入；TypeHandler 做 java↔JDBC 桥（写 setParameter/读 getResult）。源码 dsmapper-annotated.html。

## 55. 批注 · exchandle（异常治理全路径）

![[exchandle.png]]

白底重做（12-29）：五条批注讲兜底类——① 全局兜底 → ② 分流闸 `!(BusinessException)` → ③ 第三方 message 是 JSON 解一层早退 → ④ 兜底 log.error+回 JSON → ⑤ filterMsgBody 剥 `$e|` 前缀。三个校验分支同型折叠；批注⑧⑨⑩⑪ 删除。源码 exchandle-annotated.html。

## 56. 批注 · metriccfg（指标埋点入口）

![[metriccfg.png]]

入口=MetricClient；自研 HTTP 推送(RestTemplate 5s/10s 超时)非 Micrometer 导出；流向见 10。全文36行。源码 metriccfg-annotated.html。

## 57. 批注 · excalarm（异常报警与通知 EM 全文）

![[excalarm.png]]

白底重做（12-31）：10 条批注讲 ExceptionManager——③ `@Developer` 方法→类→"未知"定责任人 → ⑤ 装栈/时间 → ⑥⑦ ThridParty 邮件给第三方 → ⑨ ⭐ `alarm(message)` 唯一活跃路发 Dchat → ⑧ 带 TRACE_ID。dev 早退 ① / getHandler 反查 ② 配套；⑩ Kafka 与默认邮件已停用。同型 setter、文案拼装折叠。源码 excalarm-annotated.html。已注释停用；parseMsg 4 段拆。源码 excalarm-annotated.html。

## 58. 时序 · metricpipe-sequence（指标上报全链路，白底）

![[metricpipe-sequence.png]]

六泳道四阶段：① 采集端逐页上报＋完成清单 → 接收服务幂等落库（键＝SHA256 业务身份，重传撞键复用只落一条）→ 撞键回读比对内容；② 状态机租约＋CAS 抢任务 → 投影成文档、同事务写 outbox → 轮询逐条发 Kafka → Flink 加工写 ES；③ 发布前按 documentId 回读 ES 核对内容指纹，全部对上才标 PUBLISHED（以数据库为准）；④ 查询返回“当时已发布”的那一版。卡片：归档幂等／投递不丢不重／以数据库为准。交互版 [[metricpipe-sequence.html]] · 矢量 [[metricpipe-sequence.svg]]。机制 [[10-指标上报链路]]§一、§十。

## 59. 批注 · outbox（设计代码作图：enqueue 落箱 + publishOutbox 投递）

![[outbox-annotated.png]]

设计代码一律作图的首例：真实控制流＋同型省略＋三级定位。⭐核心4＝事务内幂等落箱 L44／并发撞键回查冻结行 L47／租约批量领取 claimBatch L177／领取+回查一致 require L186；次级＝findByKey L38／checkSameContent L40／findDue L168。桥接：enqueue 只落箱不投递，投递=publishOutbox 另一方法。交互版 [[outbox-annotated.html]]；机制 [[10-指标上报链路]]§四。

## 60. 时序 · twophase-sequence（两阶段采集：分页+完成清单，archify 浅色）

![[twophase-sequence.png]]

archify sequence 浅色美化版（替代手写 SVG）：三泳道（采集/接收归档/核对状态机）＋三段带；页2 丢失(dashed)、清单先到≠页齐(note)、接收端只归档不认完整、比对缺{2,3}→补传原固定分片→3/3+哈希✔才推进；卡片三边界（独立消息顺序不保证/零柜只发清单/无清单分不清还在发vs丢页）。交互版 [[twophase-sequence.html]] · 矢量 [[twophase-sequence.svg]]（带 trace 动画，文档嵌静态 PNG）。机制 [[10-指标上报链路]]§3.1。

## 61. 时序 · idem-sequence（接收幂等：业务身份哈希成键+撞键比对正文，archify 浅色）

![[idem-sequence.png]]

archify sequence 浅色：receive_key=SHA256(canonical([env,app,generation,kind,pageNo/COMPLETE]))；insertReceiveIfAbsent 撞 uniq(environment,receive_key)→findByKeyForUpdate 锁行→比对 body_hash(semantic 去易变)：同→幂等复用只落一条，异→RECORD_CONTENT_CONFLICT 拒绝不覆盖；卡片 canonical 保稳定/semantic 去易变/拒绝而非覆盖。交互版 [[idem-sequence.html]] · 矢量 [[idem-sequence.svg]]。机制 [[10-指标上报链路]]§3.2。

## 62. 架构 · index-btree（索引为什么快：B+树矮胖 vs 红黑树高瘦，白底）

![[index-btree.png]]

B+树：根/内部节点纯路标（16KB 页≈几百方向）→ 叶子放数据行+双向链表，1 亿行 3~4 次 IO；红黑树 2 叉、≈27 层、每跳可能一次 IO，只适合纯内存。卡片：B+树赢在哪/红黑树为何不适合磁盘/本仓 (environment,receive_key) 复合唯一索引设计。交互版 [[index-btree.html]] · 矢量 [[index-btree.svg]]。机制 [[11-数据存储与分层]]§九。

## 63. 流程 · outbox-flow（outbox 落箱与投递数据流转，白底）

![[outbox-flow.png]]

四泳道（业务事务 enqueue／MySQL／轮询 publishOutbox／Kafka）三阶段：① 落箱 findByKey 快路径→insertOutbox 严格插(≠1行抛)→撞键 catch 回查冻结行；② 领取 findDue→claimBatch 租约→findClaimed 回查一致；③ 投递逐条发 Kafka→只改行状态。卡片：为何先查再插／insertOutbox 是分片写入器／投递端保证。交互版 [[outbox-flow.html]] · 矢量 [[outbox-flow.svg]]。机制 [[10-指标上报链路]]§四。

## 64. 架构 · metriccfg-map（指标配置与 Kafka 投递·名词一张图，白底）

![[metriccfg-map.png]]

从上到下一条线：Nacos 推配置 → MetricProperties 接住 → @Validated 启动校验（配错即启动失败）→ enabled 总开关 → KafkaMetricSender 自建生产者 → 专用 Kafka 集群；旁挂四个数值配置（租约/重试/大小/开关）与 acks=all（拒绝 0：无 offset 无法回读核对）。配套 §九 名词逐条解释。交互版 [[metriccfg-map.html]] · 矢量 [[metriccfg-map.svg]]。机制 [[10-指标上报链路]]§九。

## 65. 时序 · gongdan-chain（一张工单的 12 步，白底·纠错版）

![[gongdan-chain.png]]

五泳道三阶段：① 同步提交——POST /domain/apply → 参数校验 → 预检查查 3 张表 → **⑥ 防重复提交＝查 DB 该域名有无未完工单（不是 Redis 锁）** → 起倚天流程 → 同一事务写 3 张工单表 → 返回 operating；② 异步执行——定时任务每 15 秒扫 operating（单实例锁）→ 问外部 LVS 结果（mock:8833）→ 回写 suc/fail；③ 倚天回调推进下一节点（⚠️ 无鉴权、TASK_AGREE 缺 break）。卡片纠正：提交侧防重靠查表会漏并发，Redis tryLock 是执行侧按 orderId 锁。交互版 [[gongdan-chain.html]] · 矢量 [[gongdan-chain.svg]]。机制 [[07-技术TODO]] L★。

## 66. 流程 · starter-design（Spring Boot starter 整体设计，白底）

![[starter-design.png]]

三泳道×三阶段：作者写配置类→登记清单（构建期只打包）→ 使用者 pom 引依赖 → Spring 启动时 FactoriesLoader 扫所有 jar 清单 → 登记 BeanDefinition + 条件检查（@ConditionalOnMissingBean）→ @Bean 实例化进 IoC → 业务 @Autowired 注入。卡片：三件套 / 两期（改 starter 配置要重启）/ 为什么能可覆盖（用户同名 Bean 优先，Boot3 换载体不换原理）。交互版 [[starter-design.html]] · 矢量 [[starter-design.svg]]。机制 [[07-技术TODO]] L2、[[04-starter 是什么]]。

## 验证页（learning-lab）

![[04-lab-preview.png]]

👉 交互版：[[04-lab.html]] · 04 starter 五题手写练习（先写→复制判分→揭示对照）

## 维护：再生成与同步

**作图规范（2026-12-07 立）**：① 重点标注——关键行/注记加 ⭐，图顶加「重点速览」条(2-3 结论)；② 代码注解——关键代码行行内追加灰色斜体 `// ← 中文解释`，不只靠右栏；③ 代码尽量类体全文无删减；④ 示意/非本仓代码必须标「非本仓文件」。⑤ 路径/流程类图必带「路径链」横条（A→B→C 一行主干），先主干后细节。⑥ 高亮/⭐/行内注解必须落在「实现该论断的那一行」，不得圈方法签名/包围行（如 dev 跳过应圈 isDev 判断行而非方法名）。⑦ 中和版保真减臃：控制流/签名/关键调用=真实原文逐字（零失真）；仅同型 setter/append 连跑折叠为「⋯ L范围·同型略」省略标记（可回源），不编造 prose 伪代码。⑧ 三级定位防「全屏重点」：⭐+强高亮=核心(≤3-4)；编号无高亮=次级注解；灰斜体=上下文。图顶「三级定位」条说明。⑨ 防复发 gate：badge 内容锚定（按实现语句原文唯一定位，不手挑行号）；渲染后跑签名探测器（badge 落方法签名行=可疑，参数注入/入口声明类论断除外）自动 flag；多文件按文件+行号定位。⑩ 设计/机制代码一律作图（2026-12-15 立）：文档里讲设计模式的代码段不留纯代码块堆砌，转批注中和版＋三级定位＋内容锚定（首例 outbox §59）；纯文字只留结论/生活类比/取舍，代码进图。行内注解 `.ic` 按徽章号建键、CSS 须定义，否则不渲染。⑪ 亮白底偏好（2026-12-17 立）：用户喜亮色/白底；archify 导出 light 后把画布 `#f4f5f7` 提为纯白 `#ffffff` 再截 PNG（sed 全替换），SVG 交付同样白底；后续新图默认白底。⑭ 出图后校验嵌入（2026-12-23 立）：PNG 文件名必须与文档 `![[x-annotated.png]]` 完全一致；重截脚本禁止 `replace("-annotated","")`；每次出图后跑嵌入审计（缺文件 / PNG 比 HTML 旧）并全绿才算完成。⑬ 批注图只精读架构亮点（2026-12-22 立）：⭐ 只标体现通用决策的代码（事务原子/远程补偿/幂等/租约等），业务妥协与历史包袱（手动取头/逐项 if 校验/查表防重）灰显并折叠到骨架 2–4 行+`⋯ 略`，标题直接标"历史包袱"或"缺陷见 18-切片N"；缺陷的代价进 18-改进专题，缺陷的代码不进图。⑫ 讲机制先流程后代码（2026-12-22 立）：涉及代码的章节，先放数据流转/时序图让读者建立整体流向，再放批注代码图对照；顺序反了读者会懵。

源产物在 `podman/.archify/`（archify finalize 输出）。更新一张图分三步：

```bash
A="$HOME/Desktop/learn/minemine/assets/archify"
# ① 拷 HTML 入库
cp /Users/didi/Desktop/learn/podman/.archify/<目录>/<名字>.html "$A/"
# ② 重截 PNG（高度按图调整：sequence 1300 / 其余 980~1100）
"/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" --headless=new --disable-gpu \
  --hide-scrollbars --force-device-scale-factor=2 --window-size=1440,1300 \
  --virtual-time-budget=10000 --screenshot="$A/<名字>.png" "file://$A/<名字>.html"
# ③ obsidian-git 提交（HTML+PNG 一起同步）
```

## 相关笔记

[[后端框架技能树TODO]] · [[异步选型 — 轮询 vs MQ]] · [[07-技术TODO]]