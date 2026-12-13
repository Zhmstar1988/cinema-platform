package com.cinema.movie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cinema.common.core.result.Result;
import com.cinema.movie.entity.po.MovieDO;
import com.cinema.movie.entity.dto.CreateMovieDTO;
import com.cinema.movie.event.MovieEventPublisher;
import com.cinema.movie.mapper.MovieMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/movie")
@RequiredArgsConstructor
public class MovieController {

    private final MovieMapper movieMapper;
    private final MovieEventPublisher eventPublisher;

    @GetMapping("/list")
    public Result<Page<MovieDO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        LambdaQueryWrapper<MovieDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MovieDO::getStatus, 1);
        if (categoryId != null) wrapper.eq(MovieDO::getCategoryId, categoryId);
        if (keyword != null && !keyword.isBlank()) {
            wrapper.like(MovieDO::getTitle, keyword)
                   .or().like(MovieDO::getDirector, keyword);
        }
        wrapper.orderByDesc(MovieDO::getReleaseDate).orderByDesc(MovieDO::getClickCount);
        return Result.success(movieMapper.selectPage(new Page<>(page, size), wrapper));
    }

    @GetMapping("/{id}")
    public Result<MovieDO> detail(@PathVariable Long id) {
        MovieDO movie = movieMapper.selectById(id);
        if (movie != null) {
            movie.setClickCount(movie.getClickCount() + 1);
            movieMapper.updateById(movie);
            // 缓存写入
        }
        return Result.success(movie);
    }

    @PostMapping("")
    public Result<MovieDO> create(@RequestBody CreateMovieDTO dto) {
        MovieDO movie = new MovieDO();
        movie.setTitle(dto.getTitle());
        movie.setCategoryId(dto.getCategoryId());
        movie.setDirector(dto.getDirector());
        movie.setDuration(dto.getDuration());
        movie.setReleaseDate(dto.getReleaseDate());
        movie.setDescription(dto.getDescription());
        movie.setStatus(1);
        movie.setCreateTime(LocalDateTime.now());
        movie.setUpdateTime(LocalDateTime.now());
        movieMapper.insert(movie);
        eventPublisher.publishMovieCreated(movie.getId());
        return Result.success(movie);
    }

    @PostMapping("/{id}/rating")
    public Result<Void> rate(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        int star = body.getOrDefault("star", 0);
        if (star < 1 || star > 5) return Result.fail("评分必须是 1-5");
        MovieDO m = movieMapper.selectById(id);
        if (m == null) return Result.fail("电影不存在");
        int newCount = m.getRatingCount() + 1;
        BigDecimal newAvg = m.getRatingAvg().multiply(BigDecimal.valueOf(m.getRatingCount()))
                .add(BigDecimal.valueOf(star)).divide(BigDecimal.valueOf(newCount), 2, java.math.RoundingMode.HALF_UP);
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
        eventPublisher.publishMovieRated(id, 0L, star);
        return Result.success();
    }

    @GetMapping("/category/list")
    public Result<List<Map<String, Object>>> categories() {
        return Result.success(java.util.List.of(
            Map.of("id", 1, "name", "动作片"), Map.of("id", 2, "name", "爱情片"),
            Map.of("id", 3, "name", "科幻片"), Map.of("id", 4, "name", "喜剧片"),
            Map.of("id", 5, "name", "动漫片"), Map.of("id", 6, "name", "悬疑片")
        ));
    }
}
