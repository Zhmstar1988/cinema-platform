package com.cinema.common.core.feign;

import com.cinema.common.core.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/** Feign 降级兜底 (无依赖 hystrix, 直接实现 Client 接口) */
@Slf4j
@Component
class OrderClientFallback implements OrderClient {
    @Override public Result<Object> confirmPaid(String orderNo) {
        log.warn("OrderClient fallback hit, orderNo={}", orderNo);
        return Result.fail("order-service unavailable");
    }
}
