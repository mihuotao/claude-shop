package com.mall.inventory.service;

import com.mall.inventory.entity.InvStock;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.inventory.dto.AdminStockCreateRequest;
import com.mall.inventory.dto.AdminStockUpdateRequest;

public interface StockService {
    InvStock getBySkuId(Long skuId);
    boolean lockStock(Long skuId, Integer quantity, Long orderId, String xid);
    boolean releaseStock(Long skuId, Integer quantity, Long orderId);
    boolean confirmStock(Long skuId, Integer quantity, Long orderId);
    boolean deductStock(Long skuId, Integer quantity, Long orderId);
    boolean checkStock(Long skuId, Integer quantity);
    Page<InvStock> adminPage(int pageNum, int pageSize, String keyword);
    InvStock adminCreate(AdminStockCreateRequest request);
    boolean adminUpdate(Long id, AdminStockUpdateRequest request);
    boolean adminDelete(Long id);
    boolean adjustStock(Long id, Integer delta);
}
