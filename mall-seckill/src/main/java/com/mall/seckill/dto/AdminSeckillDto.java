package com.mall.seckill.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AdminSeckillDto {
    private Long id;
    private String name;
    private Long spuId;
    private String spuName;
    private Long skuId;
    private BigDecimal seckillPrice;
    private Integer stock;
    private Integer limitPerUser;
    private Integer status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
