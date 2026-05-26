package com.mall.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.product.entity.PmsCategory;
import com.mall.product.mapper.PmsCategoryMapper;
import com.mall.product.service.CategoryService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl extends ServiceImpl<PmsCategoryMapper, PmsCategory> implements CategoryService {

    @Override
    @Cacheable(value = "categoryTree", unless = "#result == null || #result.isEmpty()")
    public List<PmsCategory> tree() {
        List<PmsCategory> all = list(new LambdaQueryWrapper<PmsCategory>()
                .eq(PmsCategory::getStatus, 1).orderByAsc(PmsCategory::getSortOrder));
        return buildTree(all, 0L);
    }

    private List<PmsCategory> buildTree(List<PmsCategory> all, Long parentId) {
        List<PmsCategory> tree = new ArrayList<>();
        for (PmsCategory cat : all) {
            if (cat.getParentId().equals(parentId)) {
                tree.add(cat);
            }
        }
        return tree;
    }

    @Override
    public List<PmsCategory> getByParentId(Long parentId) {
        return list(new LambdaQueryWrapper<PmsCategory>()
                .eq(PmsCategory::getParentId, parentId)
                .eq(PmsCategory::getStatus, 1)
                .orderByAsc(PmsCategory::getSortOrder));
    }

    @Override
    public List<Long> getChildIds(Long id) {
        List<Long> ids = new ArrayList<>();
        collectChildIds(id, ids);
        return ids;
    }

    private void collectChildIds(Long parentId, List<Long> ids) {
        List<PmsCategory> children = getByParentId(parentId);
        for (PmsCategory child : children) {
            ids.add(child.getId());
            collectChildIds(child.getId(), ids);
        }
    }
}
