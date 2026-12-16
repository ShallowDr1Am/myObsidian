# ⭐ 04 · starter 是什么：拆开一个真的给你看

> 🧭 **阅读顺序 04 / 14** ｜ ⬅️ [[03-POJO 与 DAO 层]] ｜ ➡️ [[05-服务是怎么启动的]]

> `S-starter/` 下 31 个模块，名字都长成 `S-xxx-starter`；[[01-术语表]] 叫它
> "库自带的安装说明书"。本文把本仓库**最小的一个 starter（`S-job-starter`，3 个 java 文件 96 行）完整拆开**，逐文件给你看。

## 🎯 要点

1. **starter 不是新框架，就是一个普通的 jar**，只不过它里面多了两样东西：
   **一个 `spring.factories` 声明** + **一个 `@Configuration` 类**。有了这两样，Spring Boot 启动时会**自动**读它、执行它。
2. **它的价值在"让别人少写代码"**：`S-job-starter` 被 **20+ 个服务**依赖，
   每个服务只在 pom 里写一行，就获得了 xxl-job 执行器的完整装配——**这行配置没人再抄第二遍**。
3. **starter 只提供"能力"，不提供"业务"**：starter 建**执行器**（连调度中心），
   服务写**任务本身**（`@JobHandler`）。⚠️ 本地注意：执行器会被装配，连不上调度中心时反复报错（机制与安静方法见 §6.3）。

---

## 〇、系统讲解：这套写法到底在写什么（从 new 到容器）

> 📌 把 `@Configuration`/`@Bean`/`@Conditional`/接口+实现/注入/starter 串成一条因果链：先懂**为什么**再记怎么写。配图 [[melos-annotated.png]]、[[trace-annotated.png]]。

### 0.1 起点：plain Java 的痛点（没有容器）

对象自己 `new`、依赖自己传。对象一多就乱：谁 new 谁、new 几次（单例还是多例）、换实现要改一堆 new、配置散落各处。类比：每家自己买菜做饭，换菜谱要挨家挨户改。

### 0.2 容器 idea：雇一个总务统一造+接线

把「造对象+接线」抽给一个统一管理者＝**IoC 容器**；被它管的对象＝**Bean**。业务只**声明我要什么**，不自己 new。类比：公司总务统一采购发放，员工只领用不自己买。

### 0.3 登记：告诉容器造哪些（三方式）

1. `@Component`/`@Service` 贴在类上+扫包：容器扫到就造（自家类）。
2. `@Configuration` 类里 `@Bean` 方法：方法返回值进容器（适合造**别人家的类**，如 ObjectMapper、第三方 client）。
3. 自动配置清单（spring.factories / imports）：把方式 2 打包成 starter，加依赖就自动登记。

类比：①员工自荐入职；②总务按清单外聘；③连锁总部统一下发编制。

### 0.4 注入：怎么拿到（三姿势）

构造器注入（推荐：字段 final、可单测）、字段 `@Autowired`（老姿势）、方法参数（`@Bean` 方法参数容器自动喂）。默认**按类型**找；同类型多个用 `@Qualifier`/名字区分。类比：领用按工种（类型）发，同工种多人按工号（名字）点名。

### 0.5 接口+实现：换实现不改业务

业务声明**接口**类型，容器把**实现**塞进来；换实现不改业务代码（依赖倒置）。绑定处＝`@Bean` 返回点/构造器那一处。类比：员工只认「司机」岗位不认具体某人，换司机不改员工流程。

### 0.6 条件装配：可选+可覆盖

`@ConditionalOnX`＝满足条件才造；`@ConditionalOnMissingBean`＝用户自己定义了就让位。让 starter「可选、可覆盖」而非强塞。类比：总务只在该岗位空缺时才补人。

### 0.7 starter：把登记+注入+条件打包成一个 jar

业务 pom 加一行依赖就自动获得一组 Bean，不用写配置类。类比：连锁加盟包，开店即带全套设备与编制。

### 0.8 串起来：melos 一条链

清单登记 autoconfig（① L1）→ `@Bean` 造 Default 实现（② L16，条件退让）→ 业务 dispatcher 构造器注入接口（⑥ L32）→ 调 synchronize（⑦ L71）。对照 [[trace-annotated.png]] 四步溯源。

### 0.9 没有 vs 有（对照，⭐动机）

没有容器：N 处各自 `new Default(new ObjectMapper())`，换实现/加配置要改 N 处。有容器：**一处** `@Bean` 绑定，N 处只声明接口。这套写法的全部动机＝**把接线从业务里抽走、集中管**。

![[autoconfig-sequence.png]]

*自动装配链时序（构建期 vs 启动期）· 交互版 [[autoconfig-sequence.html]]*

### 0.10 @Component vs @Configuration（登记的是什么）

共同：都是「登记成 Bean」的标记、都被扫包扫到；`@Configuration` 本身 meta-带 `@Component`，故配置类自己也是 Bean。区别：`@Component`＝「这个类本身就是 Bean」（实例进容器），贴自家业务类；`@Configuration`＝「这个类是 Bean 工厂/图纸」，里面每个 `@Bean` 方法返回值各自成 Bean，用于造**别人家的类**（没法去 jar 里贴 @Component）。⚠️ 易误判：`@Configuration` 被 CGLIB 增强（full 模式），类内 @Bean 互调走容器拿单例；@Bean 放普通 @Component 类（lite 模式）互调就是普通 new、不保证单例。选型：自家类 @Component；装配第三方/要条件/要多 Bean 用 @Configuration+@Bean。

### 0.11 声明 vs 定义 vs 容器（为什么分离）

三角色：**声明**＝注入点（构造器参数/@Autowired 字段，「我要 X」）；**定义**＝@Bean 方法/@Component 类（「怎么造」）；**容器**＝启动时按类型/名字把声明匹配到定义、造出来、管单例与生老病死。Bean＝容器造出并管着的对象。故 @Bean 是「定义/工厂」而非「声明调用」，真正声明的是注入点。**为什么分离**：调用方只写「要什么」不写「怎么造」，换实现/加条件/改单例/换 mock 只改定义一处、不动 N 个调用方（DRY+可测+松耦合）＝控制反转落地。类比：领用单（声明）不写怎么招司机；招聘培训排班（定义）在总务编制表；总务（容器）按单派人管在职。

---

## 一、先用一个反例说清它解决什么问题

### 假设没有 starter，你要在每个服务里这么干

要在 20 个服务里接入 xxl-job（一个分布式任务调度框架），每个服务都得：（下面的 @Value 是 Spring「按 key 取一项配置、塞进一个字段」的注解，一个注解只管一项。）

```java
// ❌ 没有 starter 的世界：这段代码要在 20 个服务里各写一遍
@Configuration
public class XxlJobConfig {
    @Value("${xxl.job.adminAddresses}") private String adminAddresses;
    @Value("${xxl.job.accessToken}")    private String accessToken;
    @Value("${xxl.job.executor.appName}") private String appName;
    // ... 还有 5 个 @Value

    @Bean(initMethod = "start", destroyMethod = "destroy")
    public XxlJobSpringExecutor xxlJobExecutor() {
        XxlJobSpringExecutor e = new XxlJobSpringExecutor();
        e.setAdminAddresses(adminAddresses);
        e.setAccessToken(accessToken);
        e.setIp(IpUtil.getIp());
        e.setPort(PortUtil.checkPort(port, 9000, 9100));   // 还要自己找空闲端口
        // ... 还有 4 行 setter
        return e;
    }
}
```

**后果**：
- 20 个服务 = 20 份几乎相同的代码，**升级 xxl-job 版本要改 20 处**
- 有人漏了 `e.setLogPath(...)`，只有他的服务任务日志不落盘，**排查半天**
- 新人接手，得先把这 50 行读懂才能改业务

### 有 starter 之后

```xml
<!-- ✅ 有 starter 的世界：服务侧只写这一行 -->
<dependency>
    <groupId>com.didi</groupId>
    <artifactId>S-job-starter</artifactId>
</dependency>
```

**那 50 行代码还在，但它只存在于一个地方**——`S-job-starter` 里。想改端口范围？改 starter 一处，20 个服务下次构建全部生效。

🔑 **这就是 starter 的全部意义：把「所有服务都要写的那段装配代码」收进一个 jar，让使用者只写一行依赖。** 生活类比：starter 像一个预装好的工具包——别人把零件和说明书装进一个盒子，你拿来插上就用，不用自己攒零件。

---

## 二、starter 的"三个零件"

任何一个 starter 都由三部分组成（记住这个结构，你就能自己写）：

```
┌──────────────────────────────────────────────────────┐
│  零件①  pom.xml                                      │
│    把「这个能力依赖哪些库」写进来                      │
│    例：S-job-starter 依赖 xxl-job-core               │
│    → 使用者不用自己加 xxl-job 依赖                    │
├──────────────────────────────────────────────────────┤
│  零件②  META-INF/spring.factories                    │
│    一行声明：「我的装配类叫 XXX」                      │
│    → Spring Boot 启动时会读所有 jar 的这个文件         │
├──────────────────────────────────────────────────────┤
│  零件③  XxxAutoConfig.java（@Configuration）         │
│    真正 new 对象、建 bean 的地方                       │
│    + XxxProperties.java（@ConfigurationProperties）  │
│      把 application.properties 里的配置项变成 Java 字段│
└──────────────────────────────────────────────────────┘
```

⚠️ **零件②是关键**：没有 `spring.factories`，Spring Boot **根本不知道**你 jar 里有个装配类，零件③永远不会被执行。这就是"普通 jar"和"starter"的**唯一区别**。📖 `spring.factories` 属老载体、认得即可（现代写法见 §3.2）。


## 三、完整拆开 `S-job-starter`（就 5 个文件）

### 3.0 文件清单——一个 starter 的全部家当

```
S-starter/S-job-starter/
├── pom.xml                                        ← 零件①（带依赖）
└── src/main/
    ├── resources/META-INF/spring.factories        ← 零件②（1 行声明）
    └── java/com/didi/
        ├── JobAutoConfig.java            50 行    ← 零件③（建 executor bean）
        ├── JobConfigProperties.java      28 行    ← 配置映射
        └── JobExecutorProperties.java    18 行    ← 嵌套配置
```

📌 **总共 96 行 java**。starter 通常就这么小——它不写业务，只写装配。

### 批注图（装配类逐条拆）

![[job-annotated.png]]

交互版 [[job-annotated.html]]；条件注解机制见§六。

### 3.1 零件① `pom.xml`：帮使用者"带依赖"

```xml
<parent>
    <artifactId>S-starter</artifactId>       <!-- 挂在 S-starter 下 -->
    <groupId>com.didi</groupId>
</parent>

<artifactId>S-job-starter</artifactId>

<dependencies>
    <dependency>
        <groupId>com.xuxueli</groupId>
        <artifactId>xxl-job-core</artifactId>     <!-- ★ 关键：它把依赖也带上了 -->
        <version>${xxl-job-core.version}</version>
    </dependency>
</dependencies>
```

🔑 **注意那个 `xxl-job-core`**：这是 starter 的"隐藏价值"—— **使用者不用知道 xxl-job 的存在，也不用关心它是什么版本**。版本从父 pom 的 `${xxl-job-core.version}` 来，全项目统一。

> 这也是为什么 starter 项目里 `<dependencies>` 通常写成"这个能力需要的一切"，
> 而不是"我自己需要什么"。**它是给使用者的菜单，不是给自己用的。**

### 3.2 零件② `spring.factories`：就一行

```
org.springframework.boot.autoconfigure.EnableAutoConfiguration=com.didi.JobAutoConfig
```

拆开读这句话：

| 部分 | 意思 |
|---|---|
| `org.springframework.boot.autoconfigure.EnableAutoConfiguration` | 固定的"键"——告诉 Spring Boot："我是**自动配置**类" |
| `=` | 分隔 |
| `com.didi.JobAutoConfig` | "值"——我那个装配类的**全限定名（包名+类名）** |

🔑 **Spring Boot 启动时会做这件事**：把所有 jar 里的 `spring.factories` 都读一遍，把 `EnableAutoConfiguration=` 后面的类**收集起来，逐个注册成 bean 定义**。

⚠️ 这个文件**路径和文件名都不能变**（必须是 `src/main/resources/META-INF/spring.factories`），改了就等于不存在。

> 📌 Spring Boot 2.7 还支持新写法 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`（一行一个类名）；本项目用老写法 spring.factories。✅ 规范：新 starter 用 AutoConfiguration.imports（Boot 3.x 唯一支持）。

### 3.3 零件③-a `JobConfigProperties`：把配置项变成 Java 字段

```java
@Component
@Setter @Getter
@ConditionalOnProperty(value = JobConfigProperties.enable, matchIfMissing = true)   // ①
@ConfigurationProperties(prefix = "xxl.job")                                        // ②
public class JobConfigProperties {
    public static final String enable = "task.enable";

    private String adminAddresses;        // 对应配置 xxl.job.admin-addresses
    private String accessToken;           // 对应配置 xxl.job.access-token

    @NestedConfigurationProperty
    private JobExecutorProperties executor;   // ③ 嵌套：xxl.job.executor.*
}
```

| 标注 | 意思 |
|---|---|
| ② `@ConfigurationProperties(prefix="xxl.job")` | **这就是魔法所在**：配置文件里 `xxl.job.` 开头的项，**自动**映射到本类字段。驼峰自动对连字符：字段 adminAddresses 匹配配置项 admin-addresses |
| ① `@ConditionalOnProperty("task.enable", matchIfMissing=true)` | 开关：配了 `task.enable=false` 就不生效；**没配也算生效**（`matchIfMissing`） |
| ③ `@NestedConfigurationProperty` | 支持嵌套前缀，`JobExecutorProperties` 里的 `port` 对应 `xxl.job.executor.port` |

对照 Nacos `tasktimer.properties` 里的配置（示例用占位符，真实值查 Nacos）：

```properties
xxl.job.adminAddresses=http://<内网调度中心地址>/xxl-job-admin   # 映射到字段 adminAddresses
xxl.job.executor.appName=xxx                                    # 映射到 executor.appName
```

🔑 **所以 `@ConfigurationProperties` 的作用是：省掉 7 个 `@Value`（一个注解只管一项，7 项就要写 7 遍），并且让配置项有类型、可校验。** 一句话对照：@Value 是零取单项，@ConfigurationProperties 是交一张清单、整盒装进一个对象。

### 3.4 零件③-b `JobExecutorProperties`：纯 POJO（18 行）

**这就是个纯 POJO**（见 [[03-POJO 与 DAO 层]] §二）：只有字段和 getter/setter，共 `appName`、`ip`、`port`、`logPath`、`logRetentionDays` 五个字段，职责是装下 `xxl.job.executor.*` 这几项配置。

### 3.5 零件③-c `JobAutoConfig`：真正干活的地方（50 行）

```java
@Component
@Slf4j
@ConditionalOnBean({IJobHandler.class, JobConfigProperties.class})          // ★ 见 §六
@Profile({"test", "prod", "prodhnd", "canoe", "pretest"})                   // ★ 没有 dev！
public class JobAutoConfig {

    @Bean(initMethod = "start", destroyMethod = "destroy")                  // ★ 生命周期
    public XxlJobSpringExecutor xxlJobExecutor(JobConfigProperties props) {
        log.info(">>>>>>>>>>> xxl-job config init.");
        XxlJobSpringExecutor e = new XxlJobSpringExecutor();
        e.setAdminAddresses(props.getAdminAddresses());                     // 调度中心地址
        e.setAppName(props.getExecutor().getAppName());                     // 我是谁
        e.setIp(IpUtil.getIp());                                           // 自动取本机 IP
        e.setPort(PortUtil.checkPort(props.getExecutor().getPort(), 9000, 9100));  // 自动找空闲端口
        e.setAccessToken(props.getAccessToken());
        e.setLogPath(checkFileDir(props.getExecutor().getLogPath()));       // 目录不存在就建
        e.setLogRetentionDays(props.getExecutor().getLogRetentionDays());
        return e;
    }
}
```

这一小段里藏了四个"值得学"的设计：

| 设计 | 好处 |
|---|---|
| `IpUtil.getIp()` | **不让使用者手填 IP**——填错是必然的 |
| `PortUtil.checkPort(port, 9000, 9100)` | 在指定区间**自动找一个空闲端口**——避免端口冲突 |
| `checkFileDir(...)` 里 `mkdirs()` | **自动建日志目录**——省一次"线上发现目录不存在"的事故 |
| `@Bean(initMethod="start", destroyMethod="destroy")` | 让 Spring 在**启动时调 start()、关闭时调 destroy()**——不用写 `@PostConstruct` |

🔑 **一句话总结这段代码**：它把"接入一个调度框架"需要的 7 个步骤，**固化成了一段没人能写错的代码**。

---

## 四、启动时 Spring Boot 到底怎么"发现"它

把 [[05-服务是怎么启动的]] 的时序放大到 starter 这一层：

```
服务启动
  │
  ├─ ① 扫描类路径（classpath：所有 jar 与 classes 目录）上所有 jar
  │     找出每个 jar 里的 META-INF/spring.factories
  │     → 对 S-job-starter 来说，读到：
  │        EnableAutoConfiguration = com.didi.JobAutoConfig
  │
  ├─ ② 把这些类收集成"自动配置候选清单"
  │     （本项目 31 个 starter 都会往里贡献）
  │
  ├─ ③ 逐个评估条件注解（@Conditional*）
  │     JobAutoConfig 要过三关：
  │       @ConditionalOnBean(IJobHandler)  → 这个服务有任务类吗？
  │       @ConditionalOnProperty(task.enable, matchIfMissing=true) → 开关开了吗？
  │       @Profile({test,prod,...})       → 当前环境在名单里吗？
  │     三关都过 → 注册 JobAutoConfig 这个 bean
  │
  └─ ④ 实例化它，执行 xxlJobExecutor() 方法
        → new XxlJobSpringExecutor(...)  → 连调度中心
        → 这个 bean 被放进容器，其他代码可以 @Autowired 它
```

🔑 **注意第 ③ 步**：**条件不满足就静默跳过，不报错**。所以"引了依赖但什么也没发生"是**正常现象**，不是 bug。

![[factories.png]]

👉 交互版：[[factories.html]] · 图廊 [[图廊 · archify 图集#10. spring.factories：发现与编排（sequence）|§10]]

---

## 五、服务侧怎么用：责任分得很清楚

### 5.1 服务只写一行

```xml
<!-- S-ServicesNet/S-dgw-service/pom.xml -->
<dependency>
    <groupId>com.didi</groupId>
    <artifactId>S-job-starter</artifactId>
</dependency>
```

📌 实测 24 个消费 pom 依赖 S-job-starter。Maven 按 groupId/artifactId/version 坐标拼出本地仓库路径**直接取 jar**（确定查找，不是搜索）；依赖行不写 version 时继承父 pom 的 dependencyManagement 统一管理。构建时可以只建调用方模块，新机器加 `-am` 连带把 starter 和库一起建（两步构建细节见 [[06-启动与部署]]）。

### 5.2 服务写自己的任务

📌 实测 `dgw` 里有 5 个任务类，长这样：

```java
@JobHandler(value = "loadBalanceDsiSyncJobHandler")       // ← 调度中心按这个名字触发
public class LoadBalanceDsiSyncJobHandler extends IJobHandler {
    @Override
    public ReturnT<String> execute(String param) throws Exception {
        // 真正的业务逻辑：同步 DSI 数据
    }
}
```

### 5.3 责任分工表（这是理解 starter 的关键）

|           | starter 提供                                | 服务提供                             |
| --------- | ----------------------------------------- | -------------------------------- |
| **是什么**   | 执行器（executor）：连调度中心、上报心跳、找端口、管日志目录        | 任务（handler）：`@JobHandler` 标的那段业务 |
| **代码在哪**  | `S-starter/S-job-starter`（96 行，**全项目一份**） | 各服务的 `*JobHandler.java`          |
| **改它影响谁** | 所有依赖它的 20+ 个服务                            | 只有这个服务                           |
| **谁负责**   | 基础架构/中间件团队                                | 业务团队                             |

🔑 **判断一个 starter 好不好，就看这张表**：如果 starter 里出现了"某个服务的业务逻辑"，那是**放错地方了**。

---

## 六、三个条件注解逐个拆（含一个机制易误判点）

`JobAutoConfig` 头上的三行注解，每一行都在回答一个"要不要启用"的问题：

### 6.1 `@ConditionalOnBean({IJobHandler.class, JobConfigProperties.class})`

**意思**：容器里**存在** `IJobHandler` 的实现类 + 配置类，才注册我。

**为什么这么设计**：🔑 **这是整个 starter 最聪明的一处**—— 有些服务引了 `S-job-starter` 但**一个任务都没写**（只是别的公共模块带了它）。如果没有这个条件，那些服务也会启动执行器、去连调度中心、**然后因为连不上而报错**。

有了它：**没写任务就不建执行器，也就不会有任何副作用**。

### 6.2 `@ConditionalOnProperty(value = "task.enable", matchIfMissing = true)`

**意思**：`task.enable=false` 就整体关掉；**没配置时默认开启**（`matchIfMissing`）。键名就是字符串 `task.enable`，去各模块 `application-{env}.properties` 里找同名那一行（dev 全 false、prod 大多 true）。

**为什么这么设计**：服务级**总闸**——决定"这个服务要不要接入调度"，不用改 Java 代码。本地 dev 全关就是这个意图。

⚠️ **两个准确认知**：
- **启动级开关，不是热开关**：`@ConditionalOnProperty` 只在启动装配时判断一次，改完配置**要重启**才生效；放进 Nacos 也不会热生效（热生效需要 `@RefreshScope` 那类动态读法，本类没有）。
- **总闸不是任务开关**：想停**单个**出问题的任务，首选 xxl-job 调度中心控制台点"停止"（秒级、不用重启）；`task.enable` 用于调度中心自身故障、整体摘除调度这类场景。

### 6.3 `@Profile({"test", "prod", "prodhnd", "canoe", "pretest"})` —— 环境白名单

**意思**：只在名单内的环境生效。`dev` 不在名单里，所以 dev 环境运行时执行器根本不装配。（名单本身不用背，用到再查。）

**唯一值得记的结论（直接影响本地调试）**：本地编译默认走 `test` profile（`activeByDefault=true`，见 [[05-服务是怎么启动的]] §三），test **在**名单里，服务里又有 `IJobHandler`，于是**执行器在本地会被真的创建出来**，去连内网调度中心又连不上，结果**每 60 秒一条错误日志**。

📌 实测（本机 `acl` 跑了 6 小时）：**启动成功**、任务注册成功，但调度中心不可达，重试了 **337 次**，**日志撑到 25 MB**，全是重试堆栈。完整启动时间线见 [[14-系统生命周期全景]] §一，实测摘要见 [[06-启动与部署]]。

🔑 **所以准确的说法是**：`xxl-job` 地址不可达**不会让服务启动失败**——服务看着一切正常，比"启动失败"更隐蔽。

⚠️ 顺带一个容易被误判的细节：配置项 `xxl.job.executor.logpath` 是**Linux 路径**（值查 Nacos `tasktimer.properties`），在 macOS 上创建会失败，但 `mkdirs()` 只是返回 `false` 不抛异常，所以**也不会报错**——安静地按原样用（详见 [[08-日志治理]]）。

**想让它安静**（三种正解，按推荐度）：
1. 本地 Nacos 里把 `task.enable` 设为 `false`（或改本地 properties），**重启**——不用改代码，最干净
2. 把 `xxl.job.adminAddresses` 指向一个本地 mock（假调度中心）
3. 把运行环境切到 `dev`（`spring.profiles.active=dev`），dev 不在名单，执行器就不创建。⚠️ 注意 `-P` 是 Maven 构建 profile，`@Profile` 读的是运行时 Spring profile，两者不是一回事。

> 📌 两件事分开：starter 机制本身无误；内网地址硬编码属当年配置管理取舍（背景见 [[12-设计模式、最佳实践与设计缺陷]] §4.11）。更好的做法：中间件地址走配置中心/环境变量，本地可覆盖（06 的 12 个覆盖参数即此思路）。

---

## 七、starter vs 普通 jar vs 复制粘贴

| | 普通 jar（如 `S-Entity`） | **starter** | 复制粘贴 |
|---|---|---|---|
| 有没有 `spring.factories` | 无 | **有** | — |
| 引入了要做什么 | 用它提供的类（`new`、`@Autowired`） | **什么都不用做，自动装配好** | — |
| 使用者要写的代码 | 调用代码 | **一行 pom** | 50 行配置 ×20 处 |
| 升级时改几处 | 一处 | **一处** | 20 处 |
| 命名习惯 | `S-Entity` | **`S-xxx-starter`** | — |

🔑 **判别法**：
- `S-Entity`、`S-Dao`、`S-Core` 是**普通库**，你要主动用它（`import` 它的类）
- `S-job-starter`、`S-datasource-stable-starter` 是 **starter**，它主动装配好一切，你只写业务

---

## 八、本项目 31 个 starter 的分类

📌 实测 `S-starter/` 下 31 个模块，按用途分四类（完整名单见 [[02-模块地图]]）：

| 类别 | 数量 | 举例 | 干什么 |
|---|---|---|---|
| **数据源** | 6 | `S-datasource-stable-starter` | 按域装配 Druid + MyBatis（见 [[09-Dao 与 Entity 设计]]） |
| **中间件** | 10 | `S-job-starter` | 各种外部依赖的接入 |
| **框架能力** | 9 | `S-log-starter` | 日志/加密/RPC/异常处理等横切能力 |
| **业务集成** | 6 | `S-user-starter` | 对内部平台（CMP/用户/礼品/YT）的封装 |

> 📌 注意 `S-exception-reslove-starter` 是项目自带的拼写错误（应 `resolve`），
> 同类的还有 `insetCount`（应 `insertCount`）——**看代码时别以为是自己眼花**。

---

## 九、为什么 `S-datasource` 故意**没有** `spring.factories`

| | 骨架 `S-datasource` | 按域 `S-datasource-stable-starter` 等 5 个 |
|---|---|---|
| 有没有 `spring.factories` | **📌 没有** | 📌 有 |
| 结果 | **不会**被自动装配，靠主应用的**组件扫描**生效 | **会**被自动装配 |
| 为什么这么设计 | 它里面是**路由骨架/注入器/审计**——属于"基础设施"，应由主应用显式控制何时生效 | 每个域要独立开关，必须能被 `@ConditionalOnBean` 单独判断 |

白话版：`spring.factories` 就是把自己挂上 Boot 的「自动执行名单」——挂了，启动时自动跑你；不挂，只有主应用扫包（组件扫描）或 `@Import` 点名才跑你，所以挂不挂是「选哪条生效路径」的设计选择，不是 starter 的必备装饰。📌 实测 31 个 starter 里 7 个不挂（S-datasource / ddmq-v2 / dubbo / exception-reslove / gift / out / pii）。

⚠️ 别误判成懒加载：不挂名单管的是「要不要启用、谁来启用」（默认不启用、主应用点名才启用），不是「何时创建」（lazy）。被组件扫描或 @Import 选中后，它仍在启动期立即创建；真正的懒加载是 @Lazy——已注册但推迟到首次使用才创建。两者维度不同。

⚠️ 机制易误判点："同一类东西有的有、有的没有"——两条装配路径并存（取舍见 [[12-设计模式、最佳实践与设计缺陷]] §4.7）；排查"为什么没生效"先确认走哪条路径。✅ 规范：骨架「默认不启用、点名才启用」用 @ConditionalOnBean 显式表达。

---

## 十、自己动手：写一个 10 行的最小 starter

🧪 手写验证页：[[04-lab.html]]（HTML Reader Plus 打开；先自己写，再复制给我判，最后揭示标准答案对照）。

照着 `S-job-starter` 的骨架，一个能用的 starter 只要这些：

```
my-starter/
├── pom.xml                                  ← 依赖：spring-boot-autoconfigure
└── src/main/
    ├── resources/META-INF/spring.factories   ← 一行
    └── java/com/demo/
        ├── DemoProperties.java
        └── DemoAutoConfig.java
```

`spring.factories`：
```
org.springframework.boot.autoconfigure.EnableAutoConfiguration=com.demo.DemoAutoConfig
```

> 📖 `spring.factories` 属老载体、认得即可；✅ 现代：Boot3 练手改用 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`（内容就一行 `com.demo.DemoAutoConfig`），其余步骤与验证不变。

`DemoProperties.java`：
```java
@Getter @Setter
@ConfigurationProperties(prefix = "demo")
public class DemoProperties {
    private String greeting = "hello";     // 对应配置 demo.greeting
}
```

`DemoAutoConfig.java`：
```java
@Configuration
@EnableConfigurationProperties(DemoProperties.class)   // 让 Properties 生效
@ConditionalOnProperty("demo.enabled")                 // 开关
public class DemoAutoConfig {
    @Bean
    public String demoBean(DemoProperties props) {
        return props.getGreeting();
    }
}
```

**验证**：在任意 Spring Boot 项目里加这个依赖，配置文件写 `demo.enabled=true` / `demo.greeting=你好`，启动后容器里就有个值为"你好"的 String bean —— **你没在那个项目里写任何配置类**。


## 十一、Java 引用溯源（🔧runbook）+ 新老 starter 样板

> 📌 JS 的 export/import 是**文件级静态图**，一眼可见；Java 的 `import` 其实同样显式（编译期），**隐蔽的是运行期 Bean 接线**——接口绑到哪个实现、依赖谁注入，写在容器里而非 import 里。别满仓找 import，找「绑定点」。
>
> 📌 **Bean/IoC 容器不是老架构**：是 Spring 承重机制（Spring6/Boot3 仍核心）；老的是载体（spring.factories/javax/XML/字段注入）。✅ 更新方向＝编译期 DI/AOT（Micronaut/Quarkus/Spring6 AOT）把接线提前到构建期，概念不变。

![[trace-annotated.png]]

*代码+流程对照 · 交互版 [[trace-annotated.html]]*

**溯源四步**：
1. 找 **@Bean 返回点 / 构造器**：接口→实现的唯一绑定处（如 melos `MelosAutomationAutoConfiguration` L16 `return new DefaultMelosAutomationClient(...)`）。
2. 看 **spring.factories / AutoConfiguration.imports 清单**：哪些自动配置类被登记。
3. IDE **Find Usages / Call Hierarchy**（Ctrl+Alt+H）追调用链；@Qualifier 追同类型多 Bean。真实例：S-common-ops `FaultMelosDeliveryDispatcher` L32 注入接口、L71 调 synchronize（全程不 import 实现类）。
4. 运行期 **actuator /beans** 或断点看实际注入的是哪个实现。

**新老样板**：主读 **S-melos-starter**（2026-10，骨架干净：autoconfigure 包 + @ConditionalOnMissingBean + 构造器注入 + final + 单测）；老对照 intra/redis（📖认得即可）。项目内 starter 靠**手写+复制**（全仓 37 份同名 DataSourceConfig），无 archetype/脚手架；唯一自动生成是 `spring-boot-configuration-processor` 产配置元数据 json（不产代码）。行业「模板」=约定骨架 + IDE live template + 公司脚手架 + AI 生成，注解只是标记、套骨架填 Bean 即可。
