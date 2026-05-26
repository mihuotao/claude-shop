package com.mall.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.product.entity.PmsCategory;

import java.util.List;

public interface CategoryService extends IService<PmsCategory> {
    List<PmsCategory> tree();
    List<PmsCategory> getByParentId(Long parentId);
    List<Long> getChildIds(Long id);
}
