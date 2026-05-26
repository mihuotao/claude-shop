package com.mall.common.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/** Redis 缓存工具，自带缓存穿透防护（null值短期缓存） */
@Component
@RequiredArgsConstructor
public class RedisCache {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final long NULL_TTL_SECONDS = 60; // null值缓存60秒防穿透

    @SuppressWarnings("unchecked")
    public <T> T getOrLoad(String key, Class<T> clazz, Supplier<T> loader, long ttl, TimeUnit unit) {
        Object cached = redisTemplate.opsForValue().get(key);
        if (cached != null) {
            if (cached instanceof NullMarker) return null;
            return (T) cached;
        }

        T value = loader.get();
        if (value != null) {
            redisTemplate.opsForValue().set(key, value, ttl, unit);
        } else {
            // 缓存null标记，防止穿透
            redisTemplate.opsForValue().set(key, NullMarker.INSTANCE, NULL_TTL_SECONDS, TimeUnit.SECONDS);
        }
        return value;
    }

    public void delete(String key) {
        redisTemplate.delete(key);
    }

    public void set(String key, Object value, long ttl, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, ttl, unit);
    }

    private static class NullMarker {
        static final NullMarker INSTANCE = new NullMarker();
    }
}
