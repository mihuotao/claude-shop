package com.mall.product.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.product.dto.SpuPageQuery;
import com.mall.product.entity.PmsSpu;

public interface SpuService extends IService<PmsSpu> {
    Page<PmsSpu> pageQuery(SpuPageQuery query);
    PmsSpu getDetail(Long id);
}
