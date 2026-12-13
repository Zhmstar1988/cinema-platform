package com.cinema.ticket.controller;

import com.cinema.common.core.result.Result;
import com.cinema.ticket.entity.po.TicketDO;
import com.cinema.ticket.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** Internal Feign endpoints - no Gateway JWT filter */
@RestController
@RequestMapping("/internal/ticket")
@RequiredArgsConstructor
public class InternalTicketController {

    private final TicketService ticketService;

    @PostMapping("/issue")
    public Result<TicketDO> issue(@RequestParam Long orderId) {
        return Result.success(ticketService.issue(orderId));
    }

    @PostMapping("/revoke")
    public Result<Void> revoke(@RequestParam Long ticketId) {
        ticketService.revoke(ticketId);
        return Result.success();
    }
}
