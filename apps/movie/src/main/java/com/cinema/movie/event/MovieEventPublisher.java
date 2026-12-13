package com.cinema.movie.event;

import com.cinema.common.core.constant.CinemaTopic;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MovieEventPublisher {

    private final RocketMQTemplate rocketMQTemplate;

    public void publishMovieCreated(Long movieId) {
        rocketMQTemplate.asyncSend(CinemaTopic.MOVIE_CREATED,
            MessageBuilder.withPayload("{\"movieId\":" + movieId + "}").build(),
            new org.apache.rocketmq.client.producer.SendCallback() {
                @Override public void onSuccess(org.apache.rocketmq.client.producer.SendResult sendResult) {
                    log.info("[MovieEvent] MOVIE_CREATED movieId={} msgId={}", movieId, sendResult.getMsgId());
                }
                @Override public void onException(Throwable throwable) {
                    log.error("[MovieEvent] MOVIE_CREATED FAILED movieId={}", movieId, throwable);
                }
            }, 3000);
    }

    public void publishMovieRated(Long movieId, Long userId, int star) {
        String payload = String.format("{\"movieId\":%d,\"userId\":%d,\"star\":%d}", movieId, userId, star);
        rocketMQTemplate.asyncSend(CinemaTopic.MOVIE_RATED, MessageBuilder.withPayload(payload).build(),
            new org.apache.rocketmq.client.producer.SendCallback() {
                @Override public void onSuccess(org.apache.rocketmq.client.producer.SendResult r) { log.info("rated {}", r.getMsgId()); }
                @Override public void onException(Throwable t) { log.error("rated fail", t); }
            }, 3000);
    }
}
