package com.cinema.ticket.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cinema.common.core.constant.CinemaTopic;
import com.cinema.common.core.exception.BizException;
import com.cinema.common.core.feign.OrderClient;
import com.cinema.common.core.feign.PaymentClient;
import com.cinema.common.core.idgenerator.SnowflakeIdGenerator;
import com.cinema.common.core.result.ErrorCode;
import com.cinema.ticket.entity.po.TicketDO;
import com.cinema.ticket.mapper.TicketMapper;
import com.cinema.ticket.service.TicketService;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketServiceImpl implements TicketService {

    private final TicketMapper ticketMapper;
    private final OrderClient orderClient;
    private final PaymentClient paymentClient;
    private final RocketMQTemplate rocketMQTemplate;
    private final SnowflakeIdGenerator idGen = new SnowflakeIdGenerator(1, 1);

    @Override
    @GlobalTransactional(name = "cinema-ticket-issue", timeoutMills = 60000, rollbackFor = Exception.class)
    public TicketDO issue(Long orderId) {
        log.info("[Seata AT] ticket.issue orderId={}", orderId);

        // 1) Feign 确认订单已支付
        var confirm = orderClient.confirmPaid(String.valueOf(orderId));
        if (confirm == null || !confirm.isSuccess()) {
            throw new BizException(ErrorCode.ORDER_STATUS_INVALID.getCode(), "订单未支付, 无法出票");
        }

        // 2) 本地查订单里携带的信息 (简化版: 实际应 Feign 取)
        // 这里用假数据演示 Seata AT 分支
        Long screeningId = idGen.nextId() % 1000;  // 占位, 真实场景从 order 里拿
        Long userId = 1L;
        String seatCode = "A10";
        String ticketNo = "TK" + String.format("%020d", idGen.nextId());

        // 3) 生成 QR Code = SHA256(orderId + screeningId + timestamp)
        String raw = orderId + ":" + screeningId + ":" + System.currentTimeMillis();
        String qrCode = sha256(raw);

        // 4) 写票
        TicketDO ticket = new TicketDO();
        ticket.setTicketNo(ticketNo);
        ticket.setOrderId(orderId);
        ticket.setScreeningId(screeningId);
        ticket.setUserId(userId);
        ticket.setSeatCode(seatCode);
        ticket.setSeatType("STANDARD");
        ticket.setQrCode(qrCode);
        ticket.setIssueTime(LocalDateTime.now());
        ticket.setStatus("ISSUED");
        ticket.setCreateTime(LocalDateTime.now());
        ticket.setUpdateTime(LocalDateTime.now());
        ticketMapper.insert(ticket);
        log.info("  [Branch] ticket saved ticketNo={}", ticketNo);

        // 5) RocketMQ TICKET_ISSUED (Seata AT 全局提交后发出)
        String payload = String.format("{\"ticketNo\":\"%s\",\"orderId\":%d,\"qr\":\"%s\"}", ticketNo, orderId, qrCode);
        rocketMQTemplate.syncSend(CinemaTopic.TICKET_ISSUED, MessageBuilder.withPayload(payload).build());

        log.info("[Seata AT] ticket.issue COMMITTED ticketNo={}", ticketNo);
        return ticket;
    }

    @Override
    @Transactional
    public boolean verify(String qrCode) {
        TicketDO t = ticketMapper.selectOne(
            new LambdaQueryWrapper<TicketDO>().eq(TicketDO::getQrCode, qrCode));
        if (t == null || "REVOKED".equals(t.getStatus())) return false;
        if ("USED".equals(t.getStatus())) return false;
        t.setStatus("USED");
        t.setUsedTime(LocalDateTime.now());
        t.setUpdateTime(LocalDateTime.now());
        ticketMapper.updateById(t);
        return true;
    }

    @Override
    @Transactional
    public void revoke(Long ticketId) {
        TicketDO t = ticketMapper.selectById(ticketId);
        if (t == null) throw new BizException(ErrorCode.TICKET_NOT_EXIST);
        if ("USED".equals(t.getStatus())) throw new BizException(ErrorCode.TICKET_ALREADY_REVOKED);
        t.setStatus("REVOKED");
        t.setRevokedTime(LocalDateTime.now());
        t.setUpdateTime(LocalDateTime.now());
        ticketMapper.updateById(t);
    }

    private static String sha256(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}
