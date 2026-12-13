package com.cinema.common.core.annotation;
import java.lang.annotation.*;
@Target(ElementType.METHOD) @Retention(RetentionPolicy.RUNTIME)
public @interface Idempotent {
    String prefix() default "IDEMPOTENT";
    String key();
    int expireSeconds() default 60;
    String message() default "请勿重复提交";
}
