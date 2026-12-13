package com.cinema.notification.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("notification")
public class NotificationDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String type;     // ORDER_PAID / TICKET_ISSUED / 等
    private String title;
    private String content;
    private String channel;  // SMS / EMAIL / WECHAT / PUSH
    private String status = "PENDING"; // PENDING / SENT / FAILED
    private LocalDateTime sentTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
