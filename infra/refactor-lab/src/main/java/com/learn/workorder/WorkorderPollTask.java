// 参考骨架·对照 dgw 缺陷 D7（日志丢栈）；同时保留 dgw 做对的两件事：15 秒定时轮询 + tryLock 单实例执行。
package com.learn.workorder;

import java.time.Duration;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 补偿轮询岗（D1 拆分后的定时岗）：捞起「已落库但远程流程没发起成功」的工单，补发起倚天流程。
 * 为什么需要它：D6 把远程调用挪到事务提交之后，提交成功但远程失败时，单子停在 PENDING，靠这里兜底。
 *
 * 保留 dgw 的优点：
 * 1. fixedDelay 15000：上一轮干完歇 15 秒再干下一轮（不是不管干没干完都硬开新一轮）。
 * 2. tryLock 单实例：服务部署多台时，每轮只让一台干活。
 *    生活类比：值班室只有一把钥匙，谁拿到谁值班，其他人这轮就休息，避免一窝蜂重复干活。
 *    tryLock（试着拿锁，拿不到立刻走人，不傻等）用 Redis setIfAbsent 实现：占座成功才值班。
 */
@Component
public class WorkorderPollTask {

    private static final Logger log = LoggerFactory.getLogger(WorkorderPollTask.class);
    private static final String POLL_LOCK_KEY = "workorder:poll:lock";

    private final StringRedisTemplate redis;
    private final JdbcTemplate jdbc;
    private final WorkorderApplyService applyService;

    public WorkorderPollTask(StringRedisTemplate redis, JdbcTemplate jdbc, WorkorderApplyService applyService) {
        this.redis = redis;
        this.jdbc = jdbc;
        this.applyService = applyService;
    }

    @Scheduled(fixedDelay = 15000)
    public void poll() {
        // 锁过期 20 秒略大于一轮间隔：持锁实例崩溃时，下一轮别的实例能接管，不会永远停摆。
        Boolean locked = redis.opsForValue().setIfAbsent(POLL_LOCK_KEY, "1", Duration.ofSeconds(20));
        if (!Boolean.TRUE.equals(locked)) {
            return; // 别的实例在值班，我这轮直接休息。
        }
        try {
            List<Long> ids = jdbc.queryForList(
                    "SELECT id FROM workorder_apply WHERE status = 'PENDING' LIMIT 50", Long.class);
            for (Long id : ids) {
                try {
                    applyService.compensateStartProcess(id);
                } catch (Exception e) {
                    // D7：log.error 带异常对象 e，栈（事故现场照片）才留得住；单条失败不影响其他工单。
                    log.error("补偿发起倚天流程失败，工单 {}", id, e);
                }
            }
        } catch (Exception e) {
            // D7：整轮失败也要带 e，只写一句「轮询失败」等于报修不附照片，师傅没法修。
            log.error("工单补偿轮询本轮失败", e);
        } finally {
            redis.delete(POLL_LOCK_KEY); // 干完活交还钥匙，下一轮大家重新抢。
        }
    }
}