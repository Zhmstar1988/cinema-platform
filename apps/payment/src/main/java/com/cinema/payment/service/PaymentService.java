package com.cinema.payment.service;

import com.cinema.payment.entity.po.PaymentDO;
import java.math.BigDecimal;

public interface PaymentService {
    String hold(Long orderId, BigDecimal amount, String payType);
    void confirm(String paymentNo);
    void refund(String paymentNo, BigDecimal amount);
}
