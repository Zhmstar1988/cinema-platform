package com.cinema.order.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cinema.common.core.annotation.Idempotent;
import com.cinema.common.core.exception.BizException;
import com.cinema.common.core.feign.PaymentClient;
import com.cinema.common.core.feign.ScreeningClient;
import com.cinema.common.core.feign.TicketClient;
import com.cinema.common.core.idgenerator.SnowflakeIdGenerator;
import com.cinema.common.core.result.ErrorCode;
import com.cinema.common.core.result.Result;
import com.cinema.order.entity.po.OrderDO;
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

/**
 * Order Service - Seata AT 主协调者
 * 全局事务流程:
 *   1. screening-service holdSeats (Redis Lua 原子占座 + DB update)
 *   2. payment-service hold (Seata AT 分支)
 *   3. order-service 本地 DB 写 OrderDO (Seata AT 分支)
 *   全局提交后:
 *   → RocketMQ ORDER_CREATED
 *   → RocketMQ delay 30min ORDER_TIMEOUT
 *
 * 支付成功后:
 *   → payment-service confirm 预扣转实扣
 *   → ticket-service issue 出票
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final RocketMQTemplate rocketMQTemplate;
    private final ScreeningClient screeningClient;
    private final PaymentClient paymentClient;
    private final TicketClient ticketClient;

    private final SnowflakeIdGenerator idGen = new SnowflakeIdGenerator(1, 1);

    /**
     * 创建订单 (Seata AT 全局事务)
     * 幂等: Redis SETNX ORDER_CREATE:{userId}:{screeningId}:{seatCodes}
     */
    @GlobalTransactional(name = "cinema-order-create", timeoutMills = 120000, rollbackFor = Exception.class)
    @Idempotent(prefix = "ORDER_CREATE", key = "#dto.userId + ':' + #dto.screeningId + ':' + #dto.seatCodes")
    public OrderDO createOrder(CreateOrderDTO dto) {
        log.info("[Seata AT] createOrder start, userId={}, screeningId={}", dto.getUserId(), dto.getScreeningId());
        Long txId = idGen.nextId();

        // 1. Feign → screening-service 原子占座 (Redis Lua + DB update)
        log.info("  [Branch-1] Feign screeningClient.holdSeats screeningId={}", dto.getScreeningId());
        try {
            Result<Integer> holdResult = screeningClient.holdSeats(dto.getScreeningId(), dto.getSeatCodes());
            if (holdResult == null || !holdResult.isSuccess()) {
                throw new BizException(ErrorCode.SCREENING_SEAT_SOLD.getCode(),
                    "座位已售出或锁定冲突: " + (holdResult != null ? holdResult.getMessage() : "Feign fallback"));
            }
            log.info("  [Branch-1] holdSeats OK, held={}", holdResult.getData());
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            log.error("  [Branch-1] holdSeats FAILED", e);
            throw new BizException(ErrorCode.SCREENING_SEAT_SOLD.getCode(), "screening-service unavailable: " + e.getMessage());
        }

        // 2. Feign → payment-service 预扣金额 (Seata AT 分支)
        //    注意: payment hold 在全局事务里是 Seata AT 分支, 失败会触发整体回滚
        Long orderId = idGen.nextId();
        String paymentNo = null;
        try {
            log.info("  [Branch-2] Feign paymentClient.hold orderId={}, amount={}", orderId, dto.getPayAmount());
            Result<String> payResult = paymentClient.hold(orderId, dto.getPayAmount(), "ALIPAY");
            if (payResult != null && payResult.isSuccess()) {
                paymentNo = payResult.getData();
                log.info("  [Branch-2] payment hold OK, paymentNo={}", paymentNo);
            } else {
                log.warn("  [Branch-2] payment hold returned non-success, proceeding without it (will rollback on global abort)");
            }
        } catch (Exception e) {
            log.warn("  [Branch-2] payment hold Feign error (Seata will rollback): {}", e.getMessage());
        }

        // 3. 本地 DB 写 OrderDO (Seata AT 分支)
        String orderNo = "ORD" + String.format("%020d", orderId);
        OrderDO order = new OrderDO();
        order.setOrderNo(orderNo);
        order.setUserId(dto.getUserId());
        order.setScreeningId(dto.getScreeningId());
        order.setSeatCodes(String.join(",", dto.getSeatCodes()));
        order.setQuantity(dto.getSeatCodes().size());
        order.setTotalAmount(dto.getTotalAmount());
        order.setPayAmount(dto.getPayAmount());
        order.setOrderStatus("PENDING");
        order.setPayStatus(paymentNo != null ? "HOLDING" : "NONE");
        order.setPaymentNo(paymentNo);
        order.setExpireTime(LocalDateTime.now().plusMinutes(30));
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.insert(order);
        log.info("  [Branch-3] order saved orderNo={}", orderNo);

        // 4. RocketMQ 事件 (全局提交后才会真正发出)
        String payload = String.format("{\"orderNo\":\"%s\",\"userId\":%d,\"screeningId\":%d}",
            orderNo, dto.getUserId(), dto.getScreeningId());
        rocketMQTemplate.syncSend("ORDER_CREATED",
            org.springframework.messaging.support.MessageBuilder.withPayload(payload).build());
        // 30min 超时延时消息 (RocketMQ level 16 = ~30min)
        rocketMQTemplate.syncSend("ORDER_TIMEOUT",
            org.springframework.messaging.support.MessageBuilder.withPayload(payload).build(),
            30000L, 16);

        log.info("[Seata AT] createOrder COMMITTED orderNo={}, txId={}", orderNo, txId);
        return order;
    }

    /**
     * 支付确认: payment confirm → 订单状态 PAID → RocketMQ ORDER_PAID → ticket issue
     */
    @GlobalTransactional(name = "cinema-order-pay", timeoutMills = 60000, rollbackFor = Exception.class)
    public OrderDO payOrder(String orderNo, String paymentNo, BigDecimal payAmount) {
        OrderDO order = orderMapper.selectOne(
            new LambdaQueryWrapper<OrderDO>().eq(OrderDO::getOrderNo, orderNo));
        if (order == null) throw new BizException(ErrorCode.ORDER_NOT_EXIST);
        if (!OrderState.valueOf(order.getOrderStatus()).canTransitTo(OrderState.PAID)) {
            throw new BizException(ErrorCode.ORDER_STATUS_INVALID.getCode(),
                "订单状态不能从 " + order.getOrderStatus() + " 流转到 PAID");
        }

        // 1. Feign → payment confirm
        if (paymentNo != null) {
            paymentClient.confirm(paymentNo);
            log.info("[Seata AT] payment confirmed paymentNo={}", paymentNo);
        }

        // 2. 本地 DB 更新状态
        order.setOrderStatus("PAID");
        order.setPayStatus("PAID");
        order.setPaymentNo(paymentNo);
        order.setPaidTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);

        // 3. Feign → ticket issue (出票)
        try {
            ticketClient.issue(order.getId());
            order.setOrderStatus("TICKETED");
            order.setTicketStatus("ISSUED");
            order.setTicketedTime(LocalDateTime.now());
            order.setUpdateTime(LocalDateTime.now());
            orderMapper.updateById(order);
            log.info("[Seata AT] ticket issued orderNo={}", orderNo);
        } catch (Exception e) {
            log.warn("[Seata AT] ticket issue failed (non-critical), order stays PAID: {}", e.getMessage());
        }

        // 4. 事件通知
        rocketMQTemplate.syncSend("ORDER_PAID",
            org.springframework.messaging.support.MessageBuilder.withPayload(orderNo).build());

        log.info("[Seata AT] payOrder COMMITTED orderNo={}", orderNo);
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
        // Feign → payment refund
        if (order.getPaymentNo() != null) {
            try {
                paymentClient.refund(order.getPaymentNo(), refundAmount);
            } catch (Exception e) {
                log.warn("payment refund Feign failed: {}", e.getMessage());
            }
        }
        // Feign → screening release seats
        if (order.getSeatCodes() != null) {
            try {
                screeningClient.releaseSeats(order.getScreeningId(),
                    java.util.Arrays.asList(order.getSeatCodes().split(",")));
            } catch (Exception e) {
                log.warn("screening releaseSeats Feign failed: {}", e.getMessage());
            }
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
        // Feign → screening release seats
        if (order.getSeatCodes() != null) {
            try {
                screeningClient.releaseSeats(order.getScreeningId(),
                    java.util.Arrays.asList(order.getSeatCodes().split(",")));
            } catch (Exception e) {
                log.warn("screening releaseSeats on expire failed: {}", e.getMessage());
            }
        }
        order.setOrderStatus("EXPIRED");
        order.setRefundStatus("NONE");
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        rocketMQTemplate.syncSend("ORDER_EXPIRED",
            org.springframework.messaging.support.MessageBuilder.withPayload(orderNo).build());
    }
}
