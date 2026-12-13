package com.cinema.payment.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("payment")
public class PaymentDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String paymentNo;
    private Long orderId;
    private BigDecimal amount;
    private String payType;
    private String status = "PENDING";
    private LocalDateTime payTime;
    private BigDecimal refundAmount = BigDecimal.ZERO;
    private LocalDateTime refundTime;
    private String payChannelResp;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
