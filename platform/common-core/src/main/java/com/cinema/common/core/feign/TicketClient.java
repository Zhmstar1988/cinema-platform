package com.cinema.common.core.feign;

import com.cinema.common.core.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * ticket-service Feign Client
 * Seata AT 出票 / 退票
 */
@FeignClient(name = "ticket-service", contextId = "ticketClient")
public interface TicketClient {

    @PostMapping("/internal/ticket/issue")
    Result<Object> issue(@RequestParam Long orderId);

    @PostMapping("/internal/ticket/revoke")
    Result<Void> revoke(@RequestParam Long ticketId);
}
