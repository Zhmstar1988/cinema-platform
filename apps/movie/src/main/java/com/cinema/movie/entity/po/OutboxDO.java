package com.cinema.movie.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("movie_outbox")
public class OutboxDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String aggregateId;
    private String aggregateType;
    private String eventType;
    private String payload;
    private String status = "PENDING";
    private Integer retryCount = 0;
    private LocalDateTime lastRetryTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    private LocalDateTime processedTime;
}
