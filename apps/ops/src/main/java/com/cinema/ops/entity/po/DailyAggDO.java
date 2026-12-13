package com.cinema.ops.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@TableName("daily_agg")
public class DailyAggDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private LocalDate statDate;
    private Long cinemaId;
    private Long hallId;
    private Long movieId;
    private Long screeningId;
    private Integer tickets;
    private BigDecimal revenue;
    private BigDecimal avgPrice;
    private BigDecimal occupancyRate;
    private LocalDate insertedAt;
}
