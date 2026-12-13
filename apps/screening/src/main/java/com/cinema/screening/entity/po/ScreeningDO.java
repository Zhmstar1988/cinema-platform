package com.cinema.screening.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@TableName("screening")
public class ScreeningDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long cinemaId;
    private Long hallId;
    private Long movieId;
    private String title;
    private LocalDate showDate;
    private LocalTime showStartTime;
    private LocalTime showEndTime;
    private Integer duration;
    private BigDecimal basePrice;
    private BigDecimal discountRate;
    private BigDecimal finalPrice;
    private Integer totalSeats;
    private Integer soldSeats = 0;
    private Integer availableSeats = 0;
    private String soldSeatCodes;
    private String status = "DRAFT";
    private LocalDateTime publishTime;
    private LocalDateTime startTime;
    private LocalDateTime finishTime;
    private String cancelReason;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
