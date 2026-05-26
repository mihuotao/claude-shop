package com.mall.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.exception.BaseException;
import com.mall.common.result.ResultCode;
import com.mall.product.dto.SpuPageQuery;
import com.mall.product.entity.PmsSpu;
import com.mall.product.mapper.PmsSpuMapper;
import com.mall.product.service.SpuService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class SpuServiceImpl extends ServiceImpl<PmsSpuMapper, PmsSpu> implements SpuService {

    @Override
    public Page<PmsSpu> pageQuery(SpuPageQuery query) {
        LambdaQueryWrapper<PmsSpu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PmsSpu::getStatus, 1);
        if (query.getCategoryId() != null) wrapper.eq(PmsSpu::getCategoryId, query.getCategoryId());
        if (query.getBrandId() != null) wrapper.eq(PmsSpu::getBrandId, query.getBrandId());
        if (StringUtils.hasText(query.getKeyword())) wrapper.like(PmsSpu::getSpuName, query.getKeyword());
        if ("sales".equals(query.getOrderBy())) wrapper.orderByDesc(PmsSpu::getSales);
        else wrapper.orderByDesc(PmsSpu::getCreateTime);
        return page(new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
    }

    @Override
    @Cacheable(value = "spuDetail", key = "#id")
    public PmsSpu getDetail(Long id) {
        PmsSpu spu = getById(id);
        if (spu == null) throw new BaseException(ResultCode.NOT_FOUND, "商品不存在");
        return spu;
    }
}
