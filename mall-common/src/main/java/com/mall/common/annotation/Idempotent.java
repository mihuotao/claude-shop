package com.mall.common.annotation;

import java.lang.annotation.*;

/** 幂等注解 — 标注在 Controller 方法上，通过 Redis + 唯一请求ID 防重复提交 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Idempotent {
    /** 幂等键前缀 */
    String value() default "";
    /** 锁持有时间（秒） */
    long expireSeconds() default 3;
}
