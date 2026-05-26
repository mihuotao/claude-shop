package com.mall.product.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.Result;
import com.mall.product.dto.SpuPageQuery;
import com.mall.product.entity.PmsSpu;
import com.mall.product.service.SpuService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/product/spu")
@RequiredArgsConstructor
public class SpuController {

    private final SpuService spuService;

    @PostMapping("/page")
    public Result<Page<PmsSpu>> page(@RequestBody SpuPageQuery query) {
        return Result.ok(spuService.pageQuery(query));
    }

    @GetMapping("/{id}")
    public Result<PmsSpu> detail(@PathVariable Long id) {
        return Result.ok(spuService.getDetail(id));
    }
}
