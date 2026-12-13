package com.cinema.common.core.feign;

import com.cinema.common.core.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * order-service Feign Client (给 ticket-service 用)
 */
@FeignClient(name = "order-service", fallback = OrderClientFallback.class)
public interface OrderClient {

    @GetMapping("/internal/order/{orderNo}/confirm")
    Result<Object> confirmPaid(@PathVariable String orderNo);
}
