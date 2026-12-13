package com.cinema.auth.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class SysUserDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("username")
    private String username;
    @TableField("password_hash")
    private String passwordHash;
    @TableField("salt")
    private String salt;
    @TableField("role")
    private String role;
    @TableField("status")
    private Integer status;
    @TableField("login_fail_count")
    private Integer loginFailCount;
    @TableField("locked_until")
    private LocalDateTime lockedUntil;
    @TableField("last_login_time")
    private LocalDateTime lastLoginTime;
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
