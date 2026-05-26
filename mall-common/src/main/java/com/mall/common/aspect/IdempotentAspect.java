package com.mall.common.aspect;

import com.mall.common.annotation.Idempotent;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.concurrent.TimeUnit;

@Aspect
@Component
@RequiredArgsConstructor
public class IdempotentAspect {

    private final StringRedisTemplate stringRedisTemplate;

    @Around("@annotation(idempotent)")
    public Object around(ProceedingJoinPoint pjp, Idempotent idempotent) throws Throwable {
        String idempotentKey = buildKey(pjp, idempotent);
        Boolean success = stringRedisTemplate.opsForValue()
                .setIfAbsent(idempotentKey, "1", idempotent.expireSeconds(), TimeUnit.SECONDS);
        if (Boolean.TRUE.equals(success)) {
            try {
                return pjp.proceed();
            } finally {
                stringRedisTemplate.delete(idempotentKey);
            }
        }
        throw new RuntimeException("请勿重复提交");
    }

    private String buildKey(ProceedingJoinPoint pjp, Idempotent idempotent) {
        MethodSignature signature = (MethodSignature) pjp.getSignature();
        String method = signature.getMethod().getName();
        String prefix = idempotent.value().isEmpty() ? method : idempotent.value();

        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String token = attrs != null ? attrs.getRequest().getHeader("Authorization") : "unknown";

        return "idempotent:" + prefix + ":" + token.hashCode() + ":" + method;
    }
}
