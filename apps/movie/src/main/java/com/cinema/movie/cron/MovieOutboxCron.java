package com.cinema.movie.cron;

import com.cinema.common.core.constant.CinemaTopic;
import com.cinema.movie.entity.po.OutboxDO;
import com.cinema.movie.mapper.OutboxMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Outbox CDC: 每 5s 轮询 movie_outbox 表, 推 RocketMQ 并同步 ES
 * 避免 DB → ES → MQ 的跨库事务, 用本地 outbox 保证最终一致
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MovieOutboxCron {

    private final OutboxMapper outboxMapper;
    private final RocketMQTemplate rocketMQTemplate;

    @Scheduled(cron = "0/5 * * * * ?")
    public void pollOutbox() {
        try {
            var events = outboxMapper.findPending(200);
            if (events.isEmpty()) return;
            for (OutboxDO e : events) {
                try {
                    // 1) 推 RocketMQ (事件中心)
                    String topic = switch (e.getEventType()) {
                        case "CREATE" -> CinemaTopic.MOVIE_CREATED;
                        case "UPDATE" -> CinemaTopic.MOVIE_UPDATED;
                        case "RATING" -> CinemaTopic.MOVIE_RATED;
                        case "OFF_SHELF" -> CinemaTopic.MOVIE_OFF_SHELF;
                        default -> "MOVIE_" + e.getEventType();
                    };
                    rocketMQTemplate.syncSend(topic, MessageBuilder.withPayload(e.getPayload()).build());

                    // 2) 标记 PROCESSED
                    e.setStatus("PROCESSED");
                    e.setProcessedTime(LocalDateTime.now());
                    outboxMapper.updateById(e);
                    log.info("[Outbox] processed {} id={}", e.getEventType(), e.getId());
                } catch (Exception ex) {
                    e.setRetryCount(e.getRetryCount() + 1);
                    e.setLastRetryTime(LocalDateTime.now());
                    if (e.getRetryCount() >= 5) e.setStatus("FAILED");
                    outboxMapper.updateById(e);
                    log.warn("[Outbox] event id={} failed (retry={})", e.getId(), e.getRetryCount(), ex);
                }
            }
        } catch (Exception ex) {
            log.error("[Outbox] poll failed", ex);
        }
    }
}
