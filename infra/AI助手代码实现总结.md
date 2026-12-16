# AI 助手代码实现总结（S-ops-tool-service）

📌 本篇只覆盖 AI 助手本身，即 `S-ServicesCmdb/S-ops-tool-service` 这一个服务，启动类 `com.didi.OpsToolApplication`。

> 🧭 **与 agent/ 系列（[[00-总览与阅读地图]]）的分工**：本篇记录实现事实与可平移机制；考证与评价（亮点 / 坑 / 为什么自研 / 选型 / 资产）在 agent/00-06。包级文件数/行数表以 agent/00§规模 为单一来源。

## 规模与形态

📌 主代码约 950 个 Java 文件（含测试约 1200）。👉 四个核心包的文件数/行数/职责分布表见 [[00-总览与阅读地图]]§规模。

📌 它是一个独立的 HTTP 服务：整个模块里 `@DubboReference`（Dubbo 远程服务引用）是 **0 处**，对外一律 HTTP。这在以 Dubbo 为主的 infra 仓库里是刻意的隔离。

📌 运行基线是 Java 8 + Spring Boot 2.7.17，这是存量约束，不是选型偏好。

## 代码分层

从外到内五层，外加一圈横切能力：

```
渠道层      assistantapi / webchat / dc / difychat / cooper
              ↓
应用编排层   UnifiedToolChatService（总调度）
             UnifiedTaskGraphEngine（任务图入口）
              ↓
规划层      planning/tool（33 文件 5730 行）+ skill（12 文件）
              ↓
图引擎层    com.didi.taskgraph（契约 → 编译 → 执行 → 绑定 → 续跑）
              ↓
工具运行时   toolruntime（注册/目录/Provider/校验/门禁/MCP）
             cmdbtool（218 文件，真正取数的业务工具）

横切：llm（模型接入）memory（记忆）knowledge+rag（知识）
      interaction（人机确认）progress（SSE）export queryview
      presentation chatrecord feedbackanalytics debug
```

## 模型接入层（llm 包）

不用任何 AI SDK，走 OpenAI 兼容协议（OpenAI 定义的一套请求/响应格式，多数模型厂商都沿用），传输层是 JDK 自带的 `HttpURLConnection`（Java 最基础的 HTTP 客户端，无需第三方库）。端点是模型地址加 `/v1/chat/completions`，鉴权头 `Authorization: Bearer <apiKey>`。

🔑 模板方法分层（父类定好流程骨架，子类只填差异步骤）：`AbstractLlmClient`（389 行）定骨架，子类只实现端点、请求头、超时、请求体、响应解析五个抽象方法；`OpenAiCompatibleLlmClient`（149 行）是 OpenAI 兼容实现，流式响应逐行解析 SSE（Server-Sent Events，服务端向客户端持续推送的单向流）的 `data:` 前缀。

配置与密钥：
- `LlmPlatformProperties` 经 Nacos（配置中心）`@RefreshScope` 热更：地址、Base64 编码的 key、有序模型列表、超时，改配置不重启。**地址和超时绑在每个模型上**，还带 `toolCalling` 标志——不是所有模型都支持工具调用（让模型按固定格式发出「调用某工具」的指令）。
- 🔑 **密钥每次调用都重新解析**（`LlmCredentialService.resolveForRequest`）：先查用户个人密钥（AES-GCM 带完整性校验的加密存库、Redis 缓存），没有就回落平台默认 key；401/403 翻译成「密钥失效」语义错误，而不是把原始 HTTP 异常抛给业务。
- 🔑 **客户端一次调用一个实例**：模型、密钥、超时全绑在这次请求上，无全局用户状态，天然没有跨用户污染（源码注释：`One-invocation OpenAI-compatible client; it holds no global user state`）。
- ⚠️ 兼容细节：`providerCompatibleTools()` 会从工具参数的 JSON Schema（参数的格式说明书）里删掉 `$schema` 字段，因为部分 OpenAI 兼容实现不认它。
- 本地另有一条独立链路：Ollama 跑 `qwen2.5:7b` 只做 embedding（把文本变成数字向量，供 RAG 使用——检索增强生成：先查资料，再让模型照着资料回答），与 chat 不共享连接。

## 双阶段线程与四道门禁（请求链路）

🔑 **双阶段线程**：同步阶段（HTTP 线程）只做准入——生成 traceId、验凭证、验模型已启用、PG（PostgreSQL）事务建会话并原子写两条消息、开 SSE 通道（120 秒超时），然后交给专用线程池异步执行；HTTP 线程立刻返回，LLM（大语言模型）再慢也不占 Tomcat 线程。

🔑 **先落库再提交异步任务**：源码注释写明是为了「避免未配置凭证的请求留下失败占位消息」——宁可拒在门外，不留脏数据。

> 生活类比：像餐厅领位员——先给你入座、记下点单（同步准入），就把单子递给后厨（异步线程）；领位员不会站在原地等菜做熟，而是继续接待下一桌。

✅ **四道门禁尽量早失败**：凭证、模型可用性、编译校验、工具权限，越靠前越便宜。就像机场安检：先查证件、再查机票、最后查行李，问题发现得越早，代价越小。

🔑 **待确认交互在规划之前恢复**（`handlePending` 先于规划）：上一轮若停在「请确认要操作哪台机器」，这一轮用户只回「确认」，不会重新规划，而是恢复上次计划接着跑。

异步主路径按意图分支：任务图执行（规划、编译、执行）、不调工具直接回答、知识库兜底、只导出。SSE 推送三段：PROGRESS（阶段事件）、FINAL（最终结果）、DONE（结束信号）；「传输层不绑架业务层」的解耦与快照恢复见 [[16-先进设计目录]] §2.2。

## 规划层：模型怎么「写计划」

`CapabilityPlanningService.plan()` 大致四步：候选召回、模型经 tool calling 提交计划、准入检查、参数证据校验。`planning/tool` 是全模块最重的包（见分层图）。

🔑 **模型不只选工具，还提议步骤之间的数据流（边）**：计划含 `calls`（步骤）和 `dataFlows`（边）两个字段，每条边描述上游哪一步的哪个输出口接到下游哪一步的哪个输入口。这是整套架构的支点。

✅ **能确定性解决的绝不问模型**：快捷命令（`ExactCommandPlanResolver`）、字面输入等都在模型之前短路。计划来源只两种：`MODEL_PROPOSED` 和 `PLATFORM_GENERATED`，知识库兜底计划只允许后者，来源非法直接拒绝。

📌 技能（skill）是比工具更高一层的封装：技能定义是**评审过、随制品发布**的（源码注释：`Reviewed definitions shipped with the application artifact`），不是运行时随便加的。

## 图引擎（com.didi.taskgraph）

自研编排引擎，概念上与 LangGraph（一个流行的 Python AI 工作流编排框架）一一对应，但形态不同。四个阶段：

- **契约**：`WorkflowNodeContract` 定义节点（绑定的工具、角色、契约版本区间、模型允许写哪些输入、每个输入允许的来源）；`WorkflowEdgeContract` 定义边（源端口到目标端口，加用途、是否必需、结果为空/多条/为 null 时的分支策略）。**边是带端口的数据流，分支策略是声明式的，不是写 if 跳转**。契约版本化激活。
- **编译**：`ToolGraphCompiler` 把计划编译成可执行步骤；结束条件 `CompletionPolicy` 两种——必需步骤全部完成，或允许部分完成。编译不过就拒绝执行并返回「请求参数不符合工具契约」——**不确定性被挡在执行之前**。
- **执行**：每一步最终调 `ToolGateway.invoke()`；步骤间传值被约束为 `InputSource` 四值之一——本轮输入、用户选择、会话焦点、上游步骤——并记录来源快照供审计和排障。
- **续跑**：中断现场序列化，配合 interaction 层实现「停下来等人、然后接着跑」。

🔑 **与 LangGraph 的根本差异只有一条：边由谁写**。LangGraph 的边是开发者用代码连的，图是静态的；这里的边是模型提议的，图是运行时编译出来的，所以必须有编译器。

> 生活类比：模型像画图纸的设计师——图纸可以大胆，但必须先过审图（编译器）才能施工，不能照着口头描述直接开工。

⚠️ 代价：没有看到运行时改图或循环回溯的机制，这一点比 LangGraph 弱。

## 工具运行时（toolruntime + cmdbtool）

🔑 **门禁做两遍，宁可冗余**：`ToolGateway.invoke()` 先过权限与 Schema 双重门禁才调 Provider；源码注释写明 Provider 内部还会**重复**这些检查。权限侧在工具执行前先问 CMDB 的用户角色服务「这个人能不能用这个工具」（带缓存）。

📌 本地工具注册也要过编译；工具目录版本化；外部 MCP（Model Context Protocol，连接外部工具的标准接口）工具有专门的治理与管理接口。

📌 `cmdbtool` 是真正取数的业务工具实现，覆盖十个域（cmdb、domain、ipnetwork、serverdiagnosis、hostcomparison、duty、normalization、analysis、knowledge、support）；其中六个是 HTTP 客户端，调的是 CMDB 其他域服务——**网关在本进程做门禁，真正取数要跨出去**。

## 记忆与知识

📌 `memory` 包（60 文件）是状态最重的地方：对话轮次存 Redis，焦点状态有 Redis 和 JDBC（Java 的标准数据库访问接口）双仓库，另有摘要、语义召回、压缩策略、token（模型文本的计量单位）预算估算。

🔑 **热状态在 Redis，冷状态和审计在数据库**——贯穿全模块的存储分工（与 [[11-数据存储与分层]] 同一思想）。

📌 知识后端两种实现：外部知识平台（SSE 流式、过滤思考内容、并发限流、失败分类）和本地 RAG；查询先经模型改写，答案带引用交付。向量库（专门存数字向量、做相似度查找的数据库）是 **PostgreSQL**，与业务库分开的数据源。

## 人机交互与状态持久化（interaction）

🔑 专门做「停下来等人确认、然后接着跑」（33 文件 2350 行）：待确认交互分澄清/确认两类，分类器判断用户回复属于哪种，再恢复执行；状态以 Redis 为主。写入用乐观并发（先不上锁，写时检查版本有没有变，变了就报冲突），冲突翻译成冲突提示而不是覆盖。

📌 分页续跑描述符与查询执行状态单独落库（JDBC），带编解码和过期。

## 交付与可观测

📌 结果装配成渠道能消费的形状（消息块、主机对比报告、列表交付）；导出是独立子系统（意图解析、策略判定、取数、文件存储、审计）。

📌 会话记录与反馈统计走外部平台（Melos/AgentHub）；调试 trace 可按 traceId 查；规划日志脱敏。还有维护闸门：白名单用户放行，其余按渠道封禁并返回配置文案。

## 代码层面的关键设计决定

✅ 八条可平移的最佳实践：

1. **双阶段线程**：同步准入（落库、开 SSE）加异步执行（专用线程池），HTTP 线程不被模型拖住。
2. **四道早失败门禁**：凭证、模型、编译、工具权限，依次检查，越靠前越便宜。
3. **模型提议边，编译器把关**：LLM 输出是待校验的计划，不是可执行的命令。
4. **客户端一次调用一实例**：无全局用户状态，天然线程安全。
5. **密钥每次解析、加密落库**：个人 key 优先，平台 key 兜底，401/403 翻译成语义错误。
6. **0 Dubbo、全 HTTP 出站**：AI 的依赖是会变的第三方，用 HTTP 隔离。
7. **确定性短路在模型之前**：快捷命令、字面输入、知识库兜底都不浪费模型调用。
8. **Redis 热状态加 JDBC 冷状态**：会话/焦点/交互在 Redis，执行状态/审计/向量在数据库。

## 现状与目标

📌 现状是 Java 8 上的手写实现。模块设计文档（`docs/history/2026-07-production-design/cmdb-assistant-overall-design.md`）说明：Spring AI（Spring 官方 AI 集成框架）2.x 基于 Boot 4、Boot 4 最低 Java 17、LangChain4j 最低 JDK 17，所以存量 Java 8 用不了现代 Java AI 框架。

📌 文档比较过四条路线（Java 8 自研 / 整体升级 / Python/LangGraph 独立服务 / Java 21 + Spring AI 独立服务），最终决策是 **Java 21 + Spring AI 独立服务**。当前代码是「暂时不允许部署 Java 21」的过渡方案：只做知识问答和少量只读查询、固定流程、不做自由 Agent 循环，文档明确写着「不应成为完整生产架构」，Java 21 服务具备条件后立即替换。目标方案目前只是决策，尚未在这个仓库落地。

🔑 即便目标方案用了 Spring AI，文档仍写明「不使用框架自带的无限工具循环作为业务编排器」「复杂工作流仍需业务层设计」——**Spring AI 省掉的是模型/流式/Tool Calling/RAG 这层标准化能力，taskgraph 和 planning 这层编排无论如何都要自己写**。

## 建议阅读路线

按依赖方向从薄到厚读：llm 客户端/密钥（最薄，先建立手感），再 webchat 线程切换，再总调度分支结构，再 taskgraph 契约/编译（理解「模型提议边」这个支点），再网关门禁、interaction 续跑，最后 memory/knowledge（最重，最后读）。
