package com.mall.seckill.consumer;

import com.mall.seckill.service.SeckillService;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class SeckillOrderConsumer {

    private final SeckillService seckillService;

    @RabbitListener(queues = "mall.seckill.order.queue", concurrency = "5-10")
    public void handleSeckillOrder(String message, Channel channel,
                                    @Header(AmqpHeaders.DELIVERY_TAG) long tag) throws IOException {
        try {
            String[] parts = message.split(":");
            Long activityId = Long.valueOf(parts[0]);
            Long skuId = Long.valueOf(parts[1]);
            Long userId = Long.valueOf(parts[2]);

            String orderNo = seckillService.createSeckillOrder(activityId, skuId, userId);
            if (orderNo != null) {
                log.info("秒杀订单创建成功: orderNo={}, userId={}, skuId={}", orderNo, userId, skuId);
            }
            channel.basicAck(tag, false);
        } catch (Exception e) {
            log.error("秒杀订单创建失败: {}", message, e);
            channel.basicNack(tag, false, true);
        }
    }
}
