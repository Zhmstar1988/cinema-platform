package com.cinema.payment.controller;

import com.cinema.common.core.result.Result;
import com.cinema.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/** Internal Feign endpoints - no Gateway JWT filter */
@RestController
@RequestMapping("/internal/payment")
@RequiredArgsConstructor
public class InternalPaymentController {

    private final PaymentService paymentService;

    @PostMapping("/hold")
    public Result<String> hold(@RequestParam Long orderId,
                               @RequestParam BigDecimal amount,
                               @RequestParam String payType) {
        return Result.success(paymentService.hold(orderId, amount, payType));
    }

    @PostMapping("/confirm")
    public Result<Void> confirm(@RequestParam String paymentNo) {
        paymentService.confirm(paymentNo);
        return Result.success();
    }

    @PostMapping("/refund")
    public Result<Void> refund(@RequestParam String paymentNo,
                               @RequestParam BigDecimal amount) {
        paymentService.refund(paymentNo, amount);
        return Result.success();
    }
}
