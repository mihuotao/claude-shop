package com.mall.order.consumer;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.order.entity.OmsOrder;
import com.mall.order.mapper.OmsOrderMapper;
import com.mall.order.service.OrderService;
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
public class OrderTimeoutConsumer {

    private final OrderService orderService;
    private final OmsOrderMapper orderMapper;

    @RabbitListener(queues = "mall.order.dead.queue")
    public void handleTimeoutOrder(String orderNo, Channel channel,
                                    @Header(AmqpHeaders.DELIVERY_TAG) long tag) throws IOException {
        try {
            OmsOrder order = orderMapper.selectOne(new LambdaQueryWrapper<OmsOrder>()
                    .eq(OmsOrder::getOrderNo, orderNo));
            if (order != null && order.getOrderStatus() == 1) {
                orderService.cancelOrder(order.getId(), "超时未支付自动取消");
                log.info("订单超时取消: {}", orderNo);
            }
            channel.basicAck(tag, false);
        } catch (Exception e) {
            log.error("处理超时订单失败: {}", orderNo, e);
            channel.basicNack(tag, false, true);
        }
    }
}
