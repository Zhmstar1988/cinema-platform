package com.cinema.search.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/** 搜索热词 (Redis ZSet 镜像) */
@Data
@TableName("search_hot_word")
public class HotWordDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String word;
    private Long searchCount = 0L;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
