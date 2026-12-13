package com.cinema.common.core.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 审计日志注解
 * 自动记录操作类型 + 操作人 + 参数摘要 + 耗时
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface AuditLog {

    /** 模块 */
    String module() default "";

    /** 操作 */
    String action() default "";

    /** 描述 */
    String description() default "";
}
