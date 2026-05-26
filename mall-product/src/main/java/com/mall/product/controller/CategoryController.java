package com.mall.product.controller;

import com.mall.common.result.Result;
import com.mall.product.entity.PmsCategory;
import com.mall.product.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/product/category")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping("/tree")
    public Result<List<PmsCategory>> tree() {
        return Result.ok(categoryService.tree());
    }

    @GetMapping("/children/{parentId}")
    public Result<List<PmsCategory>> children(@PathVariable Long parentId) {
        return Result.ok(categoryService.getByParentId(parentId));
    }
}
