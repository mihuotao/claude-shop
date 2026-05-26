package com.mall.inventory.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminStockDto {
    private Long id;
    private Long skuId;
    private String skuCode;
    private String skuName;
    private Long spuId;
    private String spuName;
    private Integer totalStock;
    private Integer availableStock;
    private Integer lockedStock;
    private Integer frozenStock;
    private Integer minStock;
    private Integer soldStock;
    private Long warehouseId;
    private LocalDateTime updateTime;
}
