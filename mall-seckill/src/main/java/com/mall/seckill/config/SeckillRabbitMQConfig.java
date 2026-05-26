package com.mall.seckill.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SeckillRabbitMQConfig {

    public static final String SECKILL_EXCHANGE = "mall.seckill.exchange";
    public static final String SECKILL_QUEUE = "mall.seckill.order.queue";
    public static final String SECKILL_KEY = "seckill.order";

    @Bean
    public TopicExchange seckillExchange() {
        return new TopicExchange(SECKILL_EXCHANGE, true, false);
    }

    @Bean
    public Queue seckillOrderQueue() {
        return new Queue(SECKILL_QUEUE, true);
    }

    @Bean
    public Binding seckillOrderBinding() {
        return BindingBuilder.bind(seckillOrderQueue()).to(seckillExchange()).with(SECKILL_KEY);
    }
}
