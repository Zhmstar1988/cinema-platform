package com.cinema.movie.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("movie_rating")
public class MovieRatingDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long movieId;
    private Long userId;
    private Integer star;
    private String comment;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
