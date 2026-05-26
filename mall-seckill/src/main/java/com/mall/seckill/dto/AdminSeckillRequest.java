package com.mall.seckill.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AdminSeckillRequest {
    private String name;
    private Long spuId;
    private Long skuId;
    private BigDecimal seckillPrice;
    private Integer stock;
    private Integer limitPerUser;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
