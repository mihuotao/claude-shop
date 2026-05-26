package com.mall.seckill.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.exception.BaseException;
import com.mall.common.result.ResultCode;
import com.mall.inventory.feign.InventoryFeignClient;
import com.mall.product.feign.ProductFeignClient;
import com.mall.product.entity.PmsSku;
import com.mall.seckill.entity.SkItem;
import com.mall.seckill.entity.SkOrder;
import com.mall.seckill.mapper.SkItemMapper;
import com.mall.seckill.mapper.SkOrderMapper;
import com.mall.seckill.service.SeckillService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class SeckillServiceImpl implements SeckillService {

    private final SkItemMapper skItemMapper;
    private final SkOrderMapper skOrderMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RedissonClient redissonClient;
    private final RabbitTemplate rabbitTemplate;
    private final ProductFeignClient productFeignClient;
    private final InventoryFeignClient inventoryFeignClient;

    private static final String STOCK_KEY = "seckill:stock:%d:%d";
    private static final String USER_KEY = "seckill:user:%d:%d";
    private static final DefaultRedisScript<Long> SECKILL_SCRIPT;

    static {
        SECKILL_SCRIPT = new DefaultRedisScript<>();
        SECKILL_SCRIPT.setLocation(new ClassPathResource("lua/seckill_deduct.lua"));
        SECKILL_SCRIPT.setResultType(Long.class);
    }

    @Override
    public int seckill(Long activityId, Long skuId, Long userId) {
        String stockKey = String.format(STOCK_KEY, activityId, skuId);
        String userKey = String.format(USER_KEY, activityId, skuId);

        // 1. 检查 Redis 库存预扣
        SkItem skItem = skItemMapper.selectOne(new LambdaQueryWrapper<SkItem>()
                .eq(SkItem::getActivityId, activityId)
                .eq(SkItem::getSkuId, skuId));

        Long result = redisTemplate.execute(
                SECKILL_SCRIPT,
                List.of(stockKey, userKey),
                String.valueOf(userId),
                String.valueOf(skItem.getLimitPerUser())
        );

        if (result == null || result != 0) {
            if (result != null && result == -1) throw new BaseException(ResultCode.FAIL, "秒杀库存不足");
            if (result != null && result == -2) throw new BaseException(ResultCode.FAIL, "超过限购数量");
            throw new BaseException(ResultCode.FAIL, "秒杀失败");
        }

        // 2. 异步下单（发送 MQ 消息）
        rabbitTemplate.convertAndSend("mall.seckill.exchange", "seckill.order",
                String.format("%d:%d:%d", activityId, skuId, userId));

        return 1;
    }

    @Override
    public void preloadStockToRedis(Long activityId) {
        List<SkItem> items = skItemMapper.selectList(new LambdaQueryWrapper<SkItem>()
                .eq(SkItem::getActivityId, activityId)
                .eq(SkItem::getStatus, 1));

        for (SkItem item : items) {
            String stockKey = String.format(STOCK_KEY, activityId, item.getSkuId());
            redisTemplate.opsForValue().set(stockKey, item.getSeckillStock());
        }
        log.info("秒杀活动 {} 库存预热完成，共 {} 个商品", activityId, items.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createSeckillOrder(Long activityId, Long skuId, Long userId) {
        String lockKey = "seckill:order:lock:" + activityId + ":" + skuId + ":" + userId;
        RLock lock = redissonClient.getLock(lockKey);
        try {
            if (lock.tryLock(3, 10, TimeUnit.SECONDS)) {
                try {
                    // 防重检查
                    Long existCount = skOrderMapper.selectCount(new LambdaQueryWrapper<SkOrder>()
                            .eq(SkOrder::getMemberId, userId)
                            .eq(SkOrder::getActivityId, activityId)
                            .eq(SkOrder::getSkuId, skuId));
                    if (existCount > 0) {
                        log.warn("重复下单: userId={}, activityId={}, skuId={}", userId, activityId, skuId);
                        return null;
                    }

                    SkItem skItem = skItemMapper.selectOne(new LambdaQueryWrapper<SkItem>()
                            .eq(SkItem::getActivityId, activityId)
                            .eq(SkItem::getSkuId, skuId));

                    String orderNo = "SK" + IdUtil.getSnowflakeNextIdStr();
                    SkOrder order = new SkOrder();
                    order.setOrderNo(orderNo);
                    order.setMemberId(userId);
                    order.setActivityId(activityId);
                    order.setSkuId(skuId);
                    order.setSkuCode(skItem.getSkuCode());
                    order.setSeckillPrice(skItem.getSeckillPrice());
                    order.setQuantity(1);
                    order.setTotalAmount(skItem.getSeckillPrice());
                    order.setOrderStatus(0); // 待支付
                    skOrderMapper.insert(order);

                    return orderNo;
                } finally {
                    lock.unlock();
                }
            }
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }
}
