package com.mall.inventory.dto;

import lombok.Data;

@Data
public class AdminStockCreateRequest {
    private Long skuId;
    private Integer totalStock;
    private Integer minStock;
    private Long warehouseId;
}
