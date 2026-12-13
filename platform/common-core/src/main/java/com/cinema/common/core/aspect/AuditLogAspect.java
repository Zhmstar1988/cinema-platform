package com.cinema.common.core.aspect;

import com.cinema.common.core.annotation.AuditLog;
import com.cinema.common.core.context.CinemaContext;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * 审计日志切面
 */
@Slf4j
@Aspect
@Component
public class AuditLogAspect {

    @Around("@annotation(com.cinema.common.core.annotation.AuditLog) || @within(com.cinema.common.core.annotation.AuditLog)")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();
        Method method = ((MethodSignature) pjp.getSignature()).getMethod();
        AuditLog ann = method.getAnnotation(AuditLog.class);
        if (ann == null) ann = pjp.getTarget().getClass().getAnnotation(AuditLog.class);
        String module = ann != null ? ann.module() : "";
        String action = ann != null ? ann.action() : method.getName();

        Long userId = CinemaContext.getUserId();
        String traceId = CinemaContext.getTraceId();

        try {
            Object result = pjp.proceed();
            long cost = System.currentTimeMillis() - start;
            log.info("[Audit] traceId={} userId={} module={} action={} cost={}ms result=OK",
                    traceId, userId, module, action, cost);
            return result;
        } catch (Throwable t) {
            long cost = System.currentTimeMillis() - start;
            log.warn("[Audit] traceId={} userId={} module={} action={} cost={}ms result=FAIL: {}",
                    traceId, userId, module, action, cost, t.getMessage());
            throw t;
        }
    }
}
