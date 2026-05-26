package com.mall.seckill.service;

public interface SeckillService {
    int seckill(Long activityId, Long skuId, Long userId);
    void preloadStockToRedis(Long activityId);
    String createSeckillOrder(Long activityId, Long skuId, Long userId);
}
