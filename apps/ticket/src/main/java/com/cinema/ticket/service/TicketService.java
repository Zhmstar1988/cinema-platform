package com.cinema.ticket.service;

import com.cinema.ticket.entity.po.TicketDO;

/**
 * TicketService - 出票/检票/退票
 */
public interface TicketService {
    TicketDO issue(Long orderId);
    boolean verify(String qrCode);
    void revoke(Long ticketId);
}
