package com.cinema.user.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("user_profile")
public class UserProfileDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String nickname;
    private String avatarUrl;
    private String phone;
    private String email;
    private Integer vipLevel = 0;
    private LocalDateTime vipExpireTime;
    private BigDecimal balance = BigDecimal.ZERO;
    private Integer points = 0;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
