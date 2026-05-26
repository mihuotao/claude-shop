package com.mall.inventory.dto;

import lombok.Data;

@Data
public class AdminStockUpdateRequest {
    private Integer totalStock;
    private Integer minStock;
    private Long warehouseId;
}
