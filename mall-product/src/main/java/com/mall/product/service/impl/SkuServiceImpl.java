package com.mall.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.exception.BaseException;
import com.mall.common.result.ResultCode;
import com.mall.product.entity.PmsSku;
import com.mall.product.mapper.PmsSkuMapper;
import com.mall.product.service.SkuService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SkuServiceImpl extends ServiceImpl<PmsSkuMapper, PmsSku> implements SkuService {

    @Override
    @Cacheable(value = "skuBySpuId", key = "#spuId")
    public List<PmsSku> getBySpuId(Long spuId) {
        return list(new LambdaQueryWrapper<PmsSku>()
                .eq(PmsSku::getSpuId, spuId)
                .eq(PmsSku::getStatus, 1));
    }

    @Override
    @Cacheable(value = "skuByCode", key = "#skuCode")
    public PmsSku getBySkuCode(String skuCode) {
        PmsSku sku = getOne(new LambdaQueryWrapper<PmsSku>().eq(PmsSku::getSkuCode, skuCode));
        if (sku == null) throw new BaseException(ResultCode.NOT_FOUND, "SKU不存在");
        return sku;
    }

    @Override
    public boolean deductStock(Long skuId, Integer quantity) {
        // Stock is managed by mall-inventory, this is a placeholder
        return true;
    }
}
