package com.cinema.payment.service.impl;

import com.cinema.common.core.constant.CinemaTopic;
import com.cinema.common.core.exception.BizException;
import com.cinema.common.core.idgenerator.SnowflakeIdGenerator;
import com.cinema.common.core.result.ErrorCode;
import com.cinema.payment.entity.po.PaymentDO;
import com.cinema.payment.mapper.PaymentMapper;
import com.cinema.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentMapper paymentMapper;
    private final RocketMQTemplate rocketMQTemplate;
    private final SnowflakeIdGenerator idGen = new SnowflakeIdGenerator(1, 1);

    @Override
    @Transactional  // Seata AT 分支事务, 由全局事务协调者拉起
    public String hold(Long orderId, BigDecimal amount, String payType) {
        String paymentNo = "PAY" + String.format("%020d", idGen.nextId());
        PaymentDO p = new PaymentDO();
        p.setPaymentNo(paymentNo);
        p.setOrderId(orderId);
        p.setAmount(amount);
        p.setPayType(payType);
        p.setStatus("PENDING");
        p.setCreateTime(LocalDateTime.now());
        p.setUpdateTime(LocalDateTime.now());
        paymentMapper.insert(p);
        log.info("[Payment] hold orderId={} paymentNo={} amount={}", orderId, paymentNo, amount);
        return paymentNo;
    }

    @Override
    @Transactional
    public void confirm(String paymentNo) {
        PaymentDO p = paymentMapper.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<PaymentDO>()
                .eq(PaymentDO::getPaymentNo, paymentNo));
        if (p == null) throw new BizException(ErrorCode.PAYMENT_NOT_EXIST);
        if ("SUCCESS".equals(p.getStatus())) throw new BizException(ErrorCode.PAYMENT_ALREADY_PAID);
        p.setStatus("SUCCESS");
        p.setPayTime(LocalDateTime.now());
        p.setUpdateTime(LocalDateTime.now());
        paymentMapper.updateById(p);
        rocketMQTemplate.syncSend(CinemaTopic.PAYMENT_SUCCESS,
            MessageBuilder.withPayload("{\"paymentNo\":\"" + paymentNo + "\"}").build());
    }

    @Override
    @Transactional
    public void refund(String paymentNo, BigDecimal amount) {
        PaymentDO p = paymentMapper.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<PaymentDO>()
                .eq(PaymentDO::getPaymentNo, paymentNo));
        if (p == null) throw new BizException(ErrorCode.PAYMENT_NOT_EXIST);
        if (!"SUCCESS".equals(p.getStatus())) throw new BizException(ErrorCode.PAYMENT_REFUND_FAILED);
        p.setStatus("REFUNDED");
        p.setRefundAmount(p.getRefundAmount().add(amount));
        p.setRefundTime(LocalDateTime.now());
        p.setUpdateTime(LocalDateTime.now());
        paymentMapper.updateById(p);
        rocketMQTemplate.syncSend(CinemaTopic.PAYMENT_REFUND,
            MessageBuilder.withPayload("{\"paymentNo\":\"" + paymentNo + "\"}").build());
    }
}
