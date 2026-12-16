// 参考骨架·对照 dgw 缺陷 D4（防重竞态）、D5（自调用事务失效）、D6（远程调用包在事务内）、D7（日志丢栈）。
package com.learn.workorder;

import java.time.Duration;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** 本类只管「申请落库，提交后再发起倚天流程」这一摊事（D1 拆分后的业务岗）。 */
@Service
public class WorkorderApplyService {

    private static final Logger log = LoggerFactory.getLogger(WorkorderApplyService.class);

    private final StringRedisTemplate redis;
    private final JdbcTemplate jdbc;

    public WorkorderApplyService(StringRedisTemplate redis, JdbcTemplate jdbc) {
        this.redis = redis;
        this.jdbc = jdbc;
    }

    /**
     * D5 修复：public 方法贴 @Transactional，rollbackFor 指定 Exception.class，且由 controller（别的类）调用。
     * 事务（一串操作要么全成要么全撤销，像转账不能只扣钱不到账）由 Spring 代理（前台代办）织入；
     * dgw 老写法 private 加 this 自调用，等于自己给自己盖章，没经过前台，章（事务）根本不生效。
     * rollbackFor 写 Exception.class：任何异常都回滚；默认只回滚运行时异常，受检异常（编译器逼你处理的）会漏网。
     */
    @Transactional(rollbackFor = Exception.class)
    public Long apply(WorkorderApplyDto dto, String operator) {
        // D4 第一道保险：Redis setIfAbsent（占座命令，座位空着才放得上名字）按域名上锁。
        // 竞态（两人同时伸手抢最后一个座位，谁抢到看运气）：dgw 只查库判断「有没有申请过」，
        // 两个请求可能同时查到「没有」然后都插入；占座是原子的（一气呵成不可打断），只有一个能占到。
        String lockKey = "workorder:apply:" + dto.getDomainName();
        Boolean locked = redis.opsForValue().setIfAbsent(lockKey, operator, Duration.ofSeconds(10));
        if (!Boolean.TRUE.equals(locked)) {
            throw new IllegalStateException("该域名正在申请中，请勿重复提交");
        }
        // 锁带 10 秒过期：就算进程半路崩溃没来得及删锁，也会自动过期，不会死锁（座位被永久占住）。
        Long id;
        try {
            // D4 第二道保险：数据库唯一索引兜底。建表约定（骨架不接真实库，仅示意）：
            // CREATE UNIQUE INDEX uk_workorder_domain ON workorder_apply (domain_name);
            // 双保险白话：小区门禁刷卡（Redis 锁）加房门钥匙只配一把（唯一索引）。
            // 门禁偶尔失灵或 Redis 抖动时，钥匙孔也保证同一域名只能插进一条记录。
            id = insertOrder(dto, operator);
        } catch (DuplicateKeyException e) {
            // 唯一索引拦下重复，说明第一道保险有空档、第二道生效了。日志带 e（附故障照片，D7）。
            log.warn("唯一索引兜底生效，重复申请被拦下，domain {}", dto.getDomainName(), e);
            throw new IllegalStateException("该域名已有申请，请勿重复提交", e);
        }
        // D6 修复：远程调用（发起倚天流程）绝不包在数据库事务里。
        // 事务期间一直占着数据库连接（通往数据库的电话线），远程一慢，线被占死，连接池就枯竭了。
        // 生活类比：先把自家账本记好锁进抽屉（本地事务提交），再出门去邮局寄信（远程调用）；
        // 别攥着抽屉钥匙去邮局排队。afterCommit（事务提交之后才执行的回调）就是「锁好抽屉再出门」。
        Long workorderId = id;
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                try {
                    startYtProcess(workorderId, operator);
                    jdbc.update("UPDATE workorder_apply SET status = 'PROCESSING' WHERE id = ?", workorderId);
                } catch (Exception e) {
                    // D7：log.error 必须带异常对象 e，否则栈（事故现场照片）丢了，只剩一句干巴巴的「坏了」。
                    // 本地已提交、远程失败不怕：WorkorderPollTask 每 15 秒轮询补偿，单子丢不了。
                    log.error("发起倚天流程失败，工单 {} 已落库，等待定时补偿", workorderId, e);
                }
            }

            @Override
            public void afterCompletion(int status) {
                // 不管提交还是回滚都退座（删锁），别占着域名不放。
                redis.delete(lockKey);
            }
        });
        return id;
    }

    /** 供 WorkorderPollTask 调用：给卡在 PENDING 的工单补发起流程。远程在事务外（D6），故这里不加事务注解。 */
    public void compensateStartProcess(Long workorderId) {
        startYtProcess(workorderId, "system");
        jdbc.update("UPDATE workorder_apply SET status = 'PROCESSING' WHERE id = ?", workorderId);
    }

    /** 普通私有工具方法，不涉及事务。D5 反对的是把「需要事务的方法」写成私有再 this 调用，普通工具方法私有没问题。 */
    private Long insertOrder(WorkorderApplyDto dto, String operator) {
        Number id = new SimpleJdbcInsert(jdbc)
                .withTableName("workorder_apply")
                .usingGeneratedKeyColumns("id")
                .executeAndReturnKey(Map.of(
                        "domain_name", dto.getDomainName(),
                        "reason", dto.getReason(),
                        "approvers", String.join(",", dto.getApproverList()),
                        "operator", operator,
                        "status", "PENDING"));
        return id.longValue();
    }

    /**
     * 发起倚天审批流程（远程调用）。骨架不接真实依赖：真实项目这里注入倚天客户端（Feign 或 HTTP）发请求，
     * 此处仅打印日志示意，但方法签名与调用时机（事务提交之后）与真实写法一致。
     */
    private void startYtProcess(Long workorderId, String operator) {
        log.info("示意：发起倚天流程，工单 {}，发起人 {}", workorderId, operator);
    }
}