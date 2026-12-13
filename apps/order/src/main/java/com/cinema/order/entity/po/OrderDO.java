package com.cinema.order.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@TableName("orders")
public class OrderDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long userId;
    private Long movieId;
    private Long screeningId;
    private Long cinemaId;
    private Long hallId;
    private String hallName;
    private String movieTitle;
    private LocalDate showDate;
    private LocalTime showTime;
    private String seatCodes;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal payAmount;
    private String payType;
    private String payStatus = "UNPAID";
    private String paymentNo;
    private String ticketStatus = "UNISSUED";
    private String refundStatus = "NONE";
    private BigDecimal refundAmount = BigDecimal.ZERO;
    private String orderStatus = "PENDING"; // PENDING/PAID/TICKETED/REFUNDED/EXPIRED
    private LocalDateTime expireTime;
    private LocalDateTime paidTime;
    private LocalDateTime ticketedTime;
    private LocalDateTime refundedTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
