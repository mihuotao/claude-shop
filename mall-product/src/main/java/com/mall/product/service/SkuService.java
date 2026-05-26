package com.mall.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.product.entity.PmsSku;

import java.util.List;

public interface SkuService extends IService<PmsSku> {
    List<PmsSku> getBySpuId(Long spuId);
    PmsSku getBySkuCode(String skuCode);
    boolean deductStock(Long skuId, Integer quantity);
}
