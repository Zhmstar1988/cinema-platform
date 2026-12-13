package com.cinema.common.core.aspect;

import com.cinema.common.core.annotation.Idempotent;
import com.cinema.common.core.exception.BizException;
import com.cinema.common.core.result.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 幂等切面: Redis SETNX 防重提交
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class IdempotentAspect {

    private final StringRedisTemplate redis;
    private static final ExpressionParser PARSER = new SpelExpressionParser();

    @Around("@annotation(idempotent)")
    public Object around(ProceedingJoinPoint pjp, Idempotent idempotent) throws Throwable {
        MethodSignature sig = (MethodSignature) pjp.getSignature();
        String key = parseKey(idempotent.key(), pjp);
        String fullKey = idempotent.prefix() + ":" + key;
        Boolean set = redis.opsForValue().setIfAbsent(fullKey, "1", idempotent.expireSeconds(), TimeUnit.SECONDS);
        if (set == null || !set) {
            log.warn("[Idempotent] duplicate request key={}", fullKey);
            throw new BizException(ErrorCode.IDEMPOTENT_ERROR.getCode(), idempotent.message());
        }
        try {
            return pjp.proceed();
        } catch (Throwable t) {
            redis.delete(fullKey); // 失败允许重试
            throw t;
        }
    }

    private String parseKey(String spel, ProceedingJoinPoint pjp) {
        if (spel == null || spel.isEmpty()) return "";
        MethodSignature sig = (MethodSignature) pjp.getSignature();
        String[] names = sig.getParameterNames();
        Object[] args = pjp.getArgs();
        EvaluationContext ctx = new StandardEvaluationContext();
        if (names != null) {
            for (int i = 0; i < names.length; i++) ctx.setVariable(names[i], args[i]);
        }
        Expression exp = PARSER.parseExpression(spel);
        Object val = exp.getValue(ctx);
        return val == null ? "" : val.toString();
    }
}
