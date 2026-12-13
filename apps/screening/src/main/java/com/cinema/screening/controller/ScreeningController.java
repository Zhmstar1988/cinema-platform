package com.cinema.screening.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cinema.common.core.result.Result;
import com.cinema.screening.entity.po.ScreeningDO;
import com.cinema.screening.mapper.ScreeningMapper;
import com.cinema.screening.service.ScreeningService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/screening")
@RequiredArgsConstructor
public class ScreeningController {

    private final ScreeningMapper screeningMapper;
    private final ScreeningService screeningService;

    @GetMapping("/list")
    public Result<Page<ScreeningDO>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long movieId,
            @RequestParam(required = false) Long cinemaId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate showDate) {
        LambdaQueryWrapper<ScreeningDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ScreeningDO::getStatus, "ON_SALE");
        if (movieId != null) wrapper.eq(ScreeningDO::getMovieId, movieId);
        if (cinemaId != null) wrapper.eq(ScreeningDO::getCinemaId, cinemaId);
        if (showDate != null) wrapper.eq(ScreeningDO::getShowDate, showDate);
        wrapper.orderByAsc(ScreeningDO::getShowDate).orderByAsc(ScreeningDO::getShowStartTime);
        return Result.success(screeningMapper.selectPage(new Page<>(page, size), wrapper));
    }

    @GetMapping("/{id}")
    public Result<ScreeningDO> detail(@PathVariable Long id) {
        return Result.success(screeningMapper.selectById(id));
    }

    @GetMapping("/{id}/seats")
    public Result<Object> seats(@PathVariable Long id) {
        ScreeningDO s = screeningMapper.selectById(id);
        if (s == null) return Result.success(null);
        return Result.success(java.util.Map.of(
            "totalSeats", s.getTotalSeats(),
            "soldSeats", s.getSoldSeats(),
            "soldSeatCodes", s.getSoldSeatCodes() != null ? s.getSoldSeatCodes().split(",") : new String[0],
            "availableSeats", s.getAvailableSeats()
        ));
    }

    @PostMapping("")
    public Result<ScreeningDO> create(@RequestBody ScreeningDO screening) {
        return Result.success(screeningService.createScreening(screening));
    }

    @PostMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable Long id) {
        screeningService.publishScreening(id);
        return Result.success();
    }

    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id, @RequestBody java.util.Map<String, String> body) {
        screeningService.cancelScreening(id, body.getOrDefault("reason", ""));
        return Result.success();
    }

    // ============ Internal Feign Endpoints ============

    /** Feign: ScreeningClient.holdSeats */
    @PostMapping("/internal/screening/hold")
    public Result<Integer> holdSeats(@RequestParam Long screeningId,
                                     @RequestParam List<String> seatCodes,
                                     @RequestHeader(value = "X-Order-Id", required = false) Long orderId) {
        Long oid = orderId != null ? orderId : System.currentTimeMillis();
        int held = screeningService.holdSeats(screeningId, oid, seatCodes);
        return Result.success(held);
    }

    /** Feign: ScreeningClient.releaseSeats */
    @PostMapping("/internal/screening/release")
    public Result<Void> releaseSeats(@RequestParam Long screeningId,
                                     @RequestParam List<String> seatCodes,
                                     @RequestHeader(value = "X-Order-Id", required = false) Long orderId) {
        Long oid = orderId != null ? orderId : System.currentTimeMillis();
        screeningService.releaseSeats(screeningId, oid, seatCodes);
        return Result.success();
    }

    /** Feign: ScreeningClient.detail */
    @GetMapping("/internal/screening/{id}")
    public Result<Object> internalDetail(@PathVariable Long id) {
        return Result.success(screeningService.getDetail(id));
    }
}
