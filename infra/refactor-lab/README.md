# dgw 工单链干净版 · 参考骨架

**声明：本目录是「参考骨架」，仅供对照学习。不接真实依赖（没有真实数据库、Redis、倚天客户端），不编译运行，不碰 /Users/didi/Desktop/work 生产仓库。** 包名 `com.learn.workorder`，代码按真实 Spring Boot 写法组织（import 齐全），需要真实依赖的方法体均标注「示意」。

## 缺陷与修复对照表（D1 至 D9）

| 编号 | dgw 缺陷（白话） | 本骨架的修复 | 落在哪个文件 |
|---|---|---|---|
| D1 | god class 2984 行，一个巨无霸类什么都管 | 拆四个小类各管一摊：接单、落库、定时补偿、收回调 | WorkorderController、WorkorderApplyService、WorkorderPollTask、YtCallbackController |
| D2 | 手写 if-else 校验入参，检得不一致还容易漏 | Bean Validation 注解加门口 `@Valid` 统一安检 | WorkorderApplyDto、WorkorderController |
| D3 | 每个方法手动调 UserNameUtil 取用户名 | `@Operator` 注解加参数解析器声明式注入，读 username 与 CMP-Header-Auth-Username 头 | Operator、OperatorArgumentResolver、WebConfig |
| D4 | 防重靠查库，两个请求同时查到「没有」就都插入（竞态） | Redis setIfAbsent 域锁，加数据库唯一索引兜底，双保险 | WorkorderApplyService |
| D5 | private 加 this 自调用、编程式事务，事务注解不生效 | public 方法贴 `@Transactional`，rollbackFor 指定 Exception.class，跨类调用让代理生效 | WorkorderApplyService |
| D6 | 起倚天流程的远程调用包在数据库事务里，远程一慢拖垮连接池 | 先本地事务落库，提交后 afterCommit 回调里再调远程；失败靠轮询补偿 | WorkorderApplyService、WorkorderPollTask |
| D7 | catch 里 log.error 不带异常对象，栈（事故现场照片）丢了 | 一律 log.error("msg", e) | WorkorderApplyService、WorkorderPollTask、YtCallbackController |
| D8 | 回调无鉴权，内网来的都信 | 先验 HMAC-SHA256 签名再处理，✅ 内网也应鉴权 | YtCallbackController |
| D9 | switch 的 TASK_AGREE 缺 break，穿透掉进 default | 类型到处理器的 Map 分发，一格一钥匙，杜绝穿透 | YtCallbackController |

## 保留的 dgw 优点（都在 WorkorderPollTask）

- 15 秒定时轮询：fixedDelay 写法，上一轮干完歇 15 秒再干下一轮。
- tryLock 单实例执行：多台部署时每轮只让一台干活，用 Redis setIfAbsent 占座实现，拿不到锁立刻休息不傻等。

## 阅读顺序

1. README.md（本文件）：先看对照表，建立全局印象。
2. WorkorderApplyDto.java：看注解怎么替掉手写校验（D2）。
3. Operator.java、OperatorArgumentResolver.java、WebConfig.java：注解、解析器、登记三件套（D3）。
4. WorkorderController.java：看入口怎么变薄，只管接单转手（D1、D2、D3）。
5. WorkorderApplyService.java：核心文件。双保险防重（D4）、事务正确姿势（D5）、远程挪到事务外（D6）、日志带栈（D7）。
6. WorkorderPollTask.java：补偿兜底，顺带看保留的定时与 tryLock 优点。
7. YtCallbackController.java：验签（D8）加 Map 分发（D9）。

## 整条链一句话串起来

申请进门先过统一安检、操作人自动递到手上；占座防重后落库，唯一索引兜底；账本锁进抽屉再出门寄信（提交后才调倚天）；寄信失败由值班员每 15 秒补寄（轮询补偿）；倚天回信先验指纹再按格子分拣（验签加 Map 分发）。

## 环境假设与边界

- 按 Spring Boot 2.x 风格书写（javax.validation 等），`Map.of` 需要 Java 9 及以上。
- 不提供 pom.xml 与启动类，不编译不运行；唯一索引建表语句、倚天客户端、回调落库均以注释或日志示意。
- 每个 Java 文件头部注释标明「参考骨架·对照 dgw 缺陷 DX」，文件均不超过 120 行。