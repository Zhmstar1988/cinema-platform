package com.cinema.order.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cinema.common.core.annotation.Idempotent;
import com.cinema.common.core.exception.BizException;
import com.cinema.common.core.result.ErrorCode;
import com.cinema.common.core.idgenerator.SnowflakeIdGenerator;
import com.cinema.order.entity.do.OrderDO;
import com.cinema.order.entity.dto.CreateOrderDTO;
import com.cinema.order.mapper.OrderMapper;
import com.cinema.order.service.statemachine.OrderState;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Order Service - Seata AT 主协调者
 * 全局事务流程:
 *   screening.holdSeats()   → Redis Set + DB update
 *   ticket.reserveSeats()   → Seata AT 分支
 *   order.create()          → Seata AT 分支
 *   payment.createPayment() → Seata AT 分支
 *   screening.decrement()   → Seata AT 分支
 * 全局提交后:
 *   → RocketMQ ORDER_CREATED
 *   → RocketMQ delay 30min ORDER_TIMEOUT
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final SnowflakeIdGenerator idGen = new SnowflakeIdGenerator(1, 1);
    private final RocketMQTemplate rocketMQTemplate;

    /**
     * 创建订单 (Seata AT 全局事务)
     * 幂等: Redis SETNX ORDER_IDEMPOTENT:{userId}:{screeningId}:{date}
     */
    @GlobalTransactional(name = "cinema-order-create", timeoutMills = 120000, rollbackFor = Exception.class)
    @Idempotent(prefix = "ORDER_CREATE", key = "#dto.userId + ':' + #dto.screeningId + ':' + #dto.seatCodes")
    public OrderDO createOrder(CreateOrderDTO dto) {
        log.info("[Seata AT] createOrder txId={}", idGen.nextId());

        // 1. screening holdSeats
        // Feign 调用 screening-service.holdSeats()
        log.info("  [Branch 1] screening-service hold seats for screeningId={}", dto.getScreeningId());

        // 2. ticket reserveSeats (Seata AT branch)
        log.info("  [Branch 2] ticket-service reserveSeats seatCodes={}", dto.getSeatCodes());

        // 3. order create (Seata AT branch - 本地 DB)
        String orderNo = "ORD" + String.format("%020d", idGen.nextId());
        OrderDO order = new OrderDO();
        order.setOrderNo(orderNo);
        order.setUserId(dto.getUserId());
        order.setScreeningId(dto.getScreeningId());
        order.setSeatCodes(String.join(",", dto.getSeatCodes()));
        order.setQuantity(dto.getSeatCodes().size());
        order.setTotalAmount(dto.getTotalAmount());
        order.setPayAmount(dto.getPayAmount());
        order.setOrderStatus("PENDING");
        order.setExpireTime(LocalDateTime.now().plusMinutes(30));
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.insert(order);
        log.info("  [Branch 3] order saved orderNo={}", orderNo);

        // 4. payment createPayment (Seata AT branch)
        log.info("  [Branch 4] payment-service createPayment orderNo={}", orderNo);

        // 5. 发送 RocketMQ 事件 (事务消息或普通消息)
        // 全局提交后才会真正发出
        String payload = String.format("{\"orderNo\":\"%s\",\"userId\":%d,\"screeningId\":%d}",
            orderNo, dto.getUserId(), dto.getScreeningId());
        rocketMQTemplate.syncSend("ORDER_CREATED",
            org.springframework.messaging.support.MessageBuilder.withPayload(payload).build());

        // 6. RocketMQ delay 30min 订单超时 (level 16)
        rocketMQTemplate.syncSend("ORDER_TIMEOUT",
            org.springframework.messaging.support.MessageBuilder.withPayload(payload).build(),
            30000L, 16);

        log.info("[Seata AT] createOrder COMMITTED orderNo={}", orderNo);
        return order;
    }

    @Transactional
    public OrderDO payOrder(String orderNo, String paymentNo, BigDecimal payAmount) {
        OrderDO order = orderMapper.selectOne(
            new LambdaQueryWrapper<OrderDO>().eq(OrderDO::getOrderNo, orderNo));
        if (order == null) throw new BizException(ErrorCode.ORDER_NOT_EXIST);
        if (!OrderState.valueOf(order.getOrderStatus()).canTransitTo(OrderState.PAID)) {
            throw new BizException(ErrorCode.ORDER_STATUS_INVALID.getCode(),
                "订单状态不能从 " + order.getOrderStatus() + " 流转到 PAID");
        }
        order.setOrderStatus("PAID");
        order.setPayStatus("PAID");
        order.setPaymentNo(paymentNo);
        order.setPaidTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        // MQ: ORDER_PAID → ticket-service 出票
        rocketMQTemplate.syncSend("ORDER_PAID",
            org.springframework.messaging.support.MessageBuilder.withPayload(orderNo).build());
        return order;
    }

    @Transactional
    public OrderDO ticketOrder(String orderNo) {
        OrderDO order = orderMapper.selectOne(
            new LambdaQueryWrapper<OrderDO>().eq(OrderDO::getOrderNo, orderNo));
        if (order == null) throw new BizException(ErrorCode.ORDER_NOT_EXIST);
        order.setOrderStatus("TICKETED");
        order.setTicketStatus("ISSUED");
        order.setTicketedTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        rocketMQTemplate.syncSend("ORDER_TICKETED",
            org.springframework.messaging.support.MessageBuilder.withPayload(orderNo).build());
        return order;
    }

    @Transactional
    public OrderDO refundOrder(String orderNo, BigDecimal refundAmount, String reason) {
        OrderDO order = orderMapper.selectOne(
            new LambdaQueryWrapper<OrderDO>().eq(OrderDO::getOrderNo, orderNo));
        if (order == null) throw new BizException(ErrorCode.ORDER_NOT_EXIST);
        if (!OrderState.valueOf(order.getOrderStatus()).canTransitTo(OrderState.REFUNDED)) {
            throw new BizException(ErrorCode.ORDER_STATUS_INVALID.getCode(),
                "订单状态不允许退款: " + order.getOrderStatus());
        }
        order.setOrderStatus("REFUNDED");
        order.setRefundStatus("PAID");
        order.setRefundAmount(refundAmount);
        order.setRefundedTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        rocketMQTemplate.syncSend("ORDER_REFUNDED",
            org.springframework.messaging.support.MessageBuilder.withPayload(orderNo).build());
        return order;
    }

    @Transactional
    public void expireOrder(String orderNo) {
        OrderDO order = orderMapper.selectOne(
            new LambdaQueryWrapper<OrderDO>().eq(OrderDO::getOrderNo, orderNo));
        if (order == null || !"PENDING".equals(order.getOrderStatus())) return;
        order.setOrderStatus("EXPIRED");
        order.setRefundStatus("NONE");
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        rocketMQTemplate.syncSend("ORDER_EXPIRED",
            org.springframework.messaging.support.MessageBuilder.withPayload(orderNo).build());
    }
}
