# L1 动手 · 把 acl 真的起起来（你敲命令，给我结论）

> 环境我已确认就绪：MySQL/Nacos/Redis/两 mock 容器都在跑，26 份配置已导入，acl 当前**正在运行**（PID 3131）。
> 本实验要你**亲手重启一次**并观察启动日志，再调接口验证门禁。命令唯一出处 [[06-启动与部署]]§3.1。
> 玩法：下面每步你自己在终端敲；「结论」空栏填你看到的现象；做完把三个观察的结论发我，我来批。

工作目录统一：`cd ~/Desktop/learn/podman`

## 步骤 0 · 停掉正在跑的 acl（为了拿到一份干净的启动日志）

```bash
bash svc.sh stop acl
```

确认已停：`bash svc.sh status acl` 应显示未运行。

## 步骤 1 · 启动（带 EXTRA_ARGS）

```bash
NOPROXY=1 EXTRA_ARGS="$(cat localnacos/idea-args.txt)" bash svc.sh start acl
```

启动约 19 秒。日志文件在：
`/Users/didi/Desktop/work/infra/S-ServicesNet/S-acl-service/target/logs/start.out`

实时跟：`tail -f /Users/didi/Desktop/work/infra/S-ServicesNet/S-acl-service/target/logs/start.out`（Ctrl+C 退出）

## 观察 1 · Nacos 拉配置在哪一行？在 Tomcat 之前还是之后？

```bash
L=/Users/didi/Desktop/work/infra/S-ServicesNet/S-acl-service/target/logs/start.out
grep -n -i "nacos\|property\|config" "$L" | head -20
grep -n "Tomcat started\|Tomcat initialized" "$L"
```

对比两个行号先后。

**结论 1**（拉配置行号 vs Tomcat 行号，谁先谁后，为什么必须这个顺序）：
＿＿＿

## 观察 2 · 有没有 `Failed to get app metadata ... dubbo://`？

```bash
grep -n "Failed to get app metadata" "$L" | head -5
```

有/没有？**没有也正常**（本地 dgw 已注册、其余懒加载）。无论有无，解释为什么不挡启动（提示：`check=false`，看 79–82 行括号）。

**结论 2**（有没有该行；它代表什么；为什么不挡启动）：
＿＿＿

## 步骤 2 · 读接口：带 / 不带 username 各调一次

```bash
curl -s -H "username: labuser" "http://127.0.0.1:8074/risk/rule/select" | head -c 120; echo
curl -s "http://127.0.0.1:8074/risk/rule/select" | head -c 120; echo
```

**发现**（两次返回一样吗？说明读接口校不校验 username）：
＿＿＿

## 观察 3 · 写接口门禁：去掉 username 再调

```bash
# 不带 username（预期被门禁拦下）
curl -s -X POST -H "Content-Type: application/json" -d '{}' "http://127.0.0.1:8074/risk/rule/create"; echo
# 带 username 但 body 故意缺字段（预期过了门禁、进入业务校验，不会真插数据）
curl -s -X POST -H "Content-Type: application/json" -H "username: labuser" -d '{}' "http://127.0.0.1:8074/risk/rule/create"; echo
```

**结论 3**（不带 username 报什么错；带 username 后错误变成什么；门禁读的是哪个头、出自哪个 starter）：
＿＿＿

## 收尾

把结论 1/2/3 + 「发现」发我。我批完会把正确答案回填到 [[07-技术TODO]] L1 验收处。
做完可 `bash svc.sh stop acl` 或留着继续玩控制台 http://127.0.0.1:8080。