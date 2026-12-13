package com.cinema.common.core.annotation;
import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;
@Target(ElementType.METHOD) @Retention(RetentionPolicy.RUNTIME)
public @interface DistributedLock {
    String prefix() default "CINEMA_LOCK";
    String key();
    long waitTime() default 3;
    long leaseTime() default 30;
    TimeUnit unit() default TimeUnit.SECONDS;
    boolean throwOnFail() default true;
    String failMessage() default "操作过于频繁";
}
