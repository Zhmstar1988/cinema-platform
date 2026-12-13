package com.cinema.common.core.aspect;

import com.cinema.common.core.annotation.DistributedLock;
import com.cinema.common.core.exception.BizException;
import com.cinema.common.core.result.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

/**
 * 分布式锁切面: Redisson 可重入锁 (SpEL 动态 key)
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class DistributedLockAspect {

    private final RedissonClient redissonClient;
    private static final ExpressionParser PARSER = new SpelExpressionParser();

    @Around("@annotation(dl)")
    public Object around(ProceedingJoinPoint pjp, DistributedLock dl) throws Throwable {
        String key = parseKey(dl.key(), pjp);
        String fullKey = dl.prefix() + ":" + key;
        RLock lock = redissonClient.getLock(fullKey);
        boolean acquired = false;
        try {
            acquired = lock.tryLock(dl.waitTime(), dl.leaseTime(), dl.unit());
            if (!acquired) {
                if (dl.throwOnFail()) throw new BizException(ErrorCode.CONCURRENT_ERROR.getCode(), dl.failMessage());
                return null;
            }
            return pjp.proceed();
        } finally {
            if (acquired && lock.isHeldByCurrentThread()) lock.unlock();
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
