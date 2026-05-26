package com.mall.product.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SkuStockDto {
    private Long skuId;
    private String skuCode;
    private String skuName;
    private BigDecimal price;
    private String specs;
    private Integer stock;
    private String spuName;
}
