package com.cinema.movie.service.impl;

import com.cinema.common.core.exception.BizException;
import com.cinema.common.core.result.ErrorCode;
import com.cinema.movie.entity.po.MovieDO;
import com.cinema.movie.entity.po.OutboxDO;
import com.cinema.movie.entity.dto.CreateMovieDTO;
import com.cinema.movie.mapper.MovieMapper;
import com.cinema.movie.mapper.OutboxMapper;
import com.cinema.movie.service.MovieService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class MovieServiceImpl implements MovieService {

    private final MovieMapper movieMapper;
    private final OutboxMapper outboxMapper;
    private final ObjectMapper om = new ObjectMapper();

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MovieDO create(CreateMovieDTO dto) {
        MovieDO m = new MovieDO();
        m.setTitle(dto.getTitle());
        m.setCategoryId(dto.getCategoryId());
        m.setDirector(dto.getDirector());
        m.setDuration(dto.getDuration());
        m.setReleaseDate(dto.getReleaseDate());
        m.setDescription(dto.getDescription());
        m.setStatus(1);
        m.setCreateTime(LocalDateTime.now());
        m.setUpdateTime(LocalDateTime.now());
        movieMapper.insert(m);

        // Outbox: 保证 CDC 最终一致
        outboxMapper.insert(buildOutbox(m.getId(), "CREATE", m));
        log.info("[Movie] created id={}, outbox written", m.getId());
        return m;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MovieDO rate(Long movieId, Long userId, int star) {
        MovieDO m = movieMapper.selectById(movieId);
        if (m == null) throw new BizException(ErrorCode.MOVIE_NOT_EXIST);
        int newCount = m.getRatingCount() + 1;
        BigDecimal newAvg = m.getRatingAvg()
                .multiply(BigDecimal.valueOf(m.getRatingCount()))
                .add(BigDecimal.valueOf(star))
                .divide(BigDecimal.valueOf(newCount), 2, RoundingMode.HALF_UP);
        m.setRatingCount(newCount);
        m.setRatingAvg(newAvg);
        switch (star) {
            case 1 -> m.setRatingStar1(m.getRatingStar1() + 1);
            case 2 -> m.setRatingStar2(m.getRatingStar2() + 1);
            case 3 -> m.setRatingStar3(m.getRatingStar3() + 1);
            case 4 -> m.setRatingStar4(m.getRatingStar4() + 1);
            case 5 -> m.setRatingStar5(m.getRatingStar5() + 1);
        }
        movieMapper.updateById(m);
        outboxMapper.insert(buildOutbox(movieId, "RATING",
                "{\"movieId\":" + movieId + ",\"userId\":" + userId + ",\"star\":" + star + "}"));
        return m;
    }

    @Override
    public MovieDO detail(Long id) {
        return movieMapper.selectById(id);
    }

    private OutboxDO buildOutbox(Long aggregateId, String eventType, Object payloadObj) {
        try {
            String payload = payloadObj instanceof String s ? s : om.writeValueAsString(payloadObj);
            OutboxDO o = new OutboxDO();
            o.setAggregateId(String.valueOf(aggregateId));
            o.setAggregateType("MOVIE");
            o.setEventType(eventType);
            o.setPayload(payload);
            o.setStatus("PENDING");
            o.setRetryCount(0);
            o.setCreateTime(LocalDateTime.now());
            return o;
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}
