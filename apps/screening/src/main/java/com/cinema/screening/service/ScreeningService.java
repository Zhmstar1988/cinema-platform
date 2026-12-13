package com.cinema.screening.service;

import com.cinema.common.core.exception.BizException;
import com.cinema.common.core.result.ErrorCode;
import com.cinema.screening.entity.po.ScreeningDO;
import com.cinema.screening.mapper.ScreeningMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 场次排片服务
 * Redis Lua 原子锁: 同一影厅同一日期同一时间段 排他
 * Redis Lua 原子占座/释放: 座位 Set SISMEMBER+SETNX+SREM 三步原子
 * Seata AT: 多库事务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScreeningService {

    private final ScreeningMapper screeningMapper;
    private final RedissonClient redissonClient;
    private final StringRedisTemplate redis;
    private final DefaultRedisScript<Long> seatReserveScript;
    private final DefaultRedisScript<Long> seatReleaseScript;

    public static final String SCREENING_LOCK_PREFIX = "CINEMA_LOCK_SCREENING";
    public static final String SCREENING_SEAT_PREFIX = "SCREENING_SEAT:";
    public static final String SCREENING_SEAT_LOCK_PREFIX = "SCREENING_SEAT_LOCK:";

    /**
     * 创建场次 (Redisson 分布式锁 + DB 冲突检测)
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
        // 初始化 Redis 可用座位集合
        if (s.getAvailableSeats() != null && s.getAvailableSeats() > 0) {
            String[] seats = new String[s.getAvailableSeats()];
            for (int i = 0; i < s.getAvailableSeats(); i++) seats[i] = "A" + (i + 1);
            redis.opsForSet().add(SCREENING_SEAT_PREFIX + id, seats);
        }
        log.info("Screening {} published, seats initialized in Redis", id);
    }

    public void cancelScreening(Long id, String reason) {
        ScreeningDO s = screeningMapper.selectById(id);
        if (s == null) throw new BizException(ErrorCode.SCREENING_NOT_EXIST);
        s.setStatus("CANCELLED");
        s.setCancelReason(reason);
        screeningMapper.updateById(s);
        // 清理 Redis 座位数据
        redis.delete(SCREENING_SEAT_PREFIX + id);
        log.info("Screening {} cancelled reason={}", id, reason);
    }

    /**
     * 原子占座 (Redis Lua)
     * KEYS[1]=SCREENING_SEAT:{screeningId}  KEYS[2]=SCREENING_SEAT_LOCK:{orderId}
     * ARGV=seatCodes + leaseSeconds
     * Returns: count on success; -1=seat sold; -2=lock conflict
     */
    public int holdSeats(Long screeningId, Long orderId, List<String> seatCodes) {
        String seatKey = SCREENING_SEAT_PREFIX + screeningId;
        String lockKey = SCREENING_SEAT_LOCK_PREFIX + orderId;
        List<String> keys = List.of(seatKey, lockKey);
        List<String> args = new ArrayList<>(seatCodes);
        args.add("1800"); // lease 30min
        Long result = redis.execute(seatReserveScript, keys, args.toArray());
        if (result == null) throw new BizException(ErrorCode.SCREENING_SEAT_LOCK_FAILED);
        long r = result;
        if (r == -1) throw new BizException(ErrorCode.SCREENING_SEAT_SOLD);
        if (r == -2) throw new BizException(ErrorCode.SCREENING_SEAT_LOCK_CONFLICT);
        // 同步更新 DB soldSeats + soldSeatCodes (Seata AT 分支更新)
        ScreeningDO s = screeningMapper.selectById(screeningId);
        if (s != null) {
            int newSold = (s.getSoldSeats() == null ? 0 : s.getSoldSeats()) + (int) r;
            s.setSoldSeats(newSold);
            s.setAvailableSeats(s.getTotalSeats() - newSold);
            screeningMapper.updateById(s);
        }
        log.info("holdSeats screeningId={} orderId={} seats={} held={}", screeningId, orderId, seatCodes, r);
        return (int) r;
    }

    /**
     * 释放座位 (Redis Lua)
     */
    public void releaseSeats(Long screeningId, Long orderId, List<String> seatCodes) {
        String seatKey = SCREENING_SEAT_PREFIX + screeningId;
        String lockKey = SCREENING_SEAT_LOCK_PREFIX + orderId;
        List<String> keys = List.of(seatKey, lockKey);
        redis.execute(seatReleaseScript, keys, seatCodes.toArray());
        log.info("releaseSeats screeningId={} orderId={} seats={}", screeningId, orderId, seatCodes);
    }

    /**
     * 查询场次详情 (供 Feign 远程调用)
     */
    public ScreeningDO getDetail(Long id) {
        return screeningMapper.selectById(id);
    }
}
