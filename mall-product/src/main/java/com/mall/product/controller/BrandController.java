package com.mall.product.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.result.Result;
import com.mall.product.entity.PmsBrand;
import com.mall.product.mapper.PmsBrandMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/product/brand")
@RequiredArgsConstructor
public class BrandController {

    private final PmsBrandMapper brandMapper;

    @GetMapping("/list")
    public Result<List<PmsBrand>> list() {
        return Result.ok(brandMapper.selectList(new LambdaQueryWrapper<PmsBrand>()
                .eq(PmsBrand::getStatus, 1).orderByAsc(PmsBrand::getSortOrder)));
    }

    @GetMapping("/{id}")
    public Result<PmsBrand> getById(@PathVariable Long id) {
        return Result.ok(brandMapper.selectById(id));
    }
}
