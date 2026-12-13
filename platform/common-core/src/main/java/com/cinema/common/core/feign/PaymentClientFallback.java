package com.cinema.common.core.feign;

import com.cinema.common.core.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Slf4j
@Component
class PaymentClientFallback implements PaymentClient {
    @Override public Result<String> hold(Long o, BigDecimal a, String t) { return Result.fail("payment-service unavailable"); }
    @Override public Result<Void> confirm(String p) { return Result.fail("payment-service unavailable"); }
    @Override public Result<Void> refund(String p, BigDecimal a) { return Result.fail("payment-service unavailable"); }
}
