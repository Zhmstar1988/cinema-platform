package com.cinema.common.core.feign;

import com.cinema.common.core.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * payment-service Feign Client
 * Seata AT 支付 / 退款 / 查询
 */
@FeignClient(name = "payment-service", fallback = PaymentClientFallback.class)
public interface PaymentClient {

    @PostMapping("/internal/payment/hold")
    Result<String> hold(@RequestParam Long orderId, @RequestParam BigDecimal amount, @RequestParam String payType);

    @PostMapping("/internal/payment/confirm")
    Result<Void> confirm(@RequestParam String paymentNo);

    @PostMapping("/internal/payment/refund")
    Result<Void> refund(@RequestParam String paymentNo, @RequestParam BigDecimal amount);
}
