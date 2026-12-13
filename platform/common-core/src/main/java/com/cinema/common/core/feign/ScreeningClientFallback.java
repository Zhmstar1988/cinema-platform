package com.cinema.common.core.feign;

import com.cinema.common.core.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.List;

@Slf4j
@Component
class ScreeningClientFallback implements ScreeningClient {
    @Override public Result<Integer> holdSeats(Long s, List<String> c) { return Result.fail("screening-service unavailable"); }
    @Override public Result<Void> releaseSeats(Long s, List<String> c) { return Result.fail("screening-service unavailable"); }
    @Override public Result<Object> detail(Long id) { return Result.fail("screening-service unavailable"); }
}
