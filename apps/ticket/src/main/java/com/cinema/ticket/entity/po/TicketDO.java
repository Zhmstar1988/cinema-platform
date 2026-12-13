package com.cinema.ticket.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("ticket")
public class TicketDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String ticketNo;
    private Long orderId;
    private Long screeningId;
    private Long userId;
    private String seatCode;
    private String seatType;
    private String qrCode;       // SHA256(orderId+screeningId+timestamp)
    private LocalDateTime issueTime;
    private String status = "ISSUED";  // ISSUED / REVOKED / USED
    private LocalDateTime usedTime;
    private LocalDateTime revokedTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
