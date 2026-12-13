package com.cinema.ticket.controller;

import com.cinema.common.core.result.Result;
import com.cinema.ticket.entity.po.TicketDO;
import com.cinema.ticket.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ticket")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    /** 出票 (Seata AT 全局事务入口) */
    @PostMapping("/issue")
    public Result<TicketDO> issue(@RequestBody Map<String, Long> body) {
        return Result.success(ticketService.issue(body.get("orderId")));
    }

    /** 检票 / 核销 (QR Code 扫描) */
    @PostMapping("/verify")
    public Result<Boolean> verify(@RequestBody Map<String, String> body) {
        return Result.success(ticketService.verify(body.get("qrCode")));
    }

    /** 退票 / 撤销 */
    @PostMapping("/{ticketId}/revoke")
    public Result<Void> revoke(@PathVariable Long ticketId) {
        ticketService.revoke(ticketId);
        return Result.success();
    }

}
