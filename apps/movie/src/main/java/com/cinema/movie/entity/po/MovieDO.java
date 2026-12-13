package com.cinema.movie.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("movie")
public class MovieDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String originalTitle;
    private Long categoryId;
    private String director;
    private String actors;
    private Integer duration;
    private LocalDate releaseDate;
    private String posterUrl;
    private String trailerUrl;
    private String description;
    private String language;
    private String region;
    private String ageRating;
    private BigDecimal ratingAvg = BigDecimal.ZERO;
    private Integer ratingCount = 0;
    private Integer ratingStar1 = 0;
    private Integer ratingStar2 = 0;
    private Integer ratingStar3 = 0;
    private Integer ratingStar4 = 0;
    private Integer ratingStar5 = 0;
    private Integer salesCount = 0;
    private BigDecimal totalRevenue = BigDecimal.ZERO;
    private Integer clickCount = 0;
    private Integer status = 1;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
