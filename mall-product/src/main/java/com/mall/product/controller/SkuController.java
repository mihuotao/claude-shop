package com.mall.product.controller;

import com.mall.common.result.Result;
import com.mall.product.entity.PmsSku;
import com.mall.product.service.SkuService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/product/sku")
@RequiredArgsConstructor
public class SkuController {

    private final SkuService skuService;

    @GetMapping("/spu/{spuId}")
    public Result<List<PmsSku>> listBySpuId(@PathVariable Long spuId) {
        return Result.ok(skuService.getBySpuId(spuId));
    }

    @GetMapping("/code/{skuCode}")
    public Result<PmsSku> getBySkuCode(@PathVariable String skuCode) {
        return Result.ok(skuService.getBySkuCode(skuCode));
    }

    @GetMapping("/{id}")
    public Result<PmsSku> getById(@PathVariable Long id) {
        return Result.ok(skuService.getById(id));
    }
}
