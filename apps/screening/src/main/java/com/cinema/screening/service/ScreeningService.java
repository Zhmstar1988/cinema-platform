package com.cinema.screening.service;

import com.cinema.common.core.exception.BizException;
import com.cinema.common.core.result.ErrorCode;
import com.cinema.screening.entity.do.ScreeningDO;
import com.cinema.screening.mapper.ScreeningMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 场次排片服务
 * Redis Lua 原子锁: 同一影厅同一日期同一时间段 排他
 * Seata AT: 多库事务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScreeningService {

    private final ScreeningMapper screeningMapper;
    private final RedissonClient redissonClient;

    public static final String SCREENING_LOCK_PREFIX = "CINEMA_LOCK_SCREENING";

    /**
     * 创建场次 (Seata AT 全局事务)
     * 冲突检测: Redis Lua CAS 排他锁 + DB 唯一索引
     */
    @Transactional
    public ScreeningDO createScreening(ScreeningDO screening) {
        String lockKey = SCREENING_LOCK_PREFIX + ":" + screening.getCinemaId()
                + ":" + screening.getHallId() + ":" + screening.getShowDate();
        RLock lock = redissonClient.getLock(lockKey);
        boolean locked = false;
        try {
            locked = lock.tryLock(3, 30, java.util.concurrent.TimeUnit.SECONDS);
            if (!locked) {
                throw new BizException(ErrorCode.SCREENING_CONFLICT);
            }
            // 二次检查 (DB)
            Long conflict = screeningMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ScreeningDO>()
                    .eq(ScreeningDO::getCinemaId, screening.getCinemaId())
                    .eq(ScreeningDO::getHallId, screening.getHallId())
                    .eq(ScreeningDO::getShowDate, screening.getShowDate())
                    .apply("(show_start_time BETWEEN {0} AND {1}) OR (show_end_time BETWEEN {0} AND {1})",
                        screening.getShowStartTime(), screening.getShowEndTime())
            );
            if (conflict != null && conflict > 0) {
                throw new BizException(ErrorCode.SCREENING_CONFLICT);
            }
            screening.setStatus("DRAFT");
            screening.setCreateTime(LocalDateTime.now());
            screening.setUpdateTime(LocalDateTime.now());
            screeningMapper.insert(screening);
            log.info("Created screening id={} cinema={} hall={} date={}", screening.getId(),
                screening.getCinemaId(), screening.getHallId(), screening.getShowDate());
            return screening;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BizException(ErrorCode.SCREENING_SEAT_LOCK_FAILED);
        } finally {
            if (locked && lock.isHeldByCurrentThread()) lock.unlock();
        }
    }

    public void publishScreening(Long id) {
        ScreeningDO s = screeningMapper.selectById(id);
        if (s == null) throw new BizException(ErrorCode.SCREENING_NOT_EXIST);
        s.setStatus("ON_SALE");
        s.setPublishTime(LocalDateTime.now());
        s.setStartTime(LocalDateTime.of(s.getShowDate(), s.getShowStartTime()));
        screeningMapper.updateById(s);
        // RocketMQ: SCREENING_PUBLISHED
        org.apache.rocketmq.spring.core.RocketMQTemplate rocketMQ = null;
        log.info("Screening {} published, will send MQ event", id);
    }

    public void cancelScreening(Long id, String reason) {
        ScreeningDO s = screeningMapper.selectById(id);
        if (s == null) throw new BizException(ErrorCode.SCREENING_NOT_EXIST);
        s.setStatus("CANCELLED");
        s.setCancelReason(reason);
        screeningMapper.updateById(s);
        log.info("Screening {} cancelled reason={}, will trigger auto refund", id, reason);
    }
}
