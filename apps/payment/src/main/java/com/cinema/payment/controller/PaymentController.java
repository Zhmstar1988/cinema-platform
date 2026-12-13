package com.cinema.payment.controller;

import com.cinema.common.core.result.Result;
import com.cinema.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    /** 预扣金额 (Seata AT 分支) */
    @PostMapping("/hold")
    public Result<String> hold(@RequestBody Map<String, Object> body) {
        Long orderId = Long.valueOf(body.get("orderId").toString());
        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        String payType = (String) body.getOrDefault("payType", "ALIPAY");
        return Result.success(paymentService.hold(orderId, amount, payType));
    }

    /** 确认支付 */
    @PostMapping("/confirm/{paymentNo}")
    public Result<Void> confirm(@PathVariable String paymentNo) {
        paymentService.confirm(paymentNo);
        return Result.success();
    }

    /** 退款 */
    @PostMapping("/refund")
    public Result<Void> refund(@RequestBody Map<String, Object> body) {
        String paymentNo = (String) body.get("paymentNo");
        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        paymentService.refund(paymentNo, amount);
        return Result.success();
    }

}
