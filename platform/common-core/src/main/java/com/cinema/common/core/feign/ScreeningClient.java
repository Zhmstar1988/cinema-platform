package com.cinema.common.core.feign;

import com.cinema.common.core.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "screening-service", fallback = ScreeningClientFallback.class)
public interface ScreeningClient {
    @PostMapping("/internal/screening/hold")
    Result<Integer> holdSeats(@RequestParam Long screeningId, @RequestParam List<String> seatCodes);
    @PostMapping("/internal/screening/release")
    Result<Void> releaseSeats(@RequestParam Long screeningId, @RequestParam List<String> seatCodes);
    @GetMapping("/internal/screening/{id}")
    Result<Object> detail(@PathVariable Long id);
}
