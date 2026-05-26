package com.mall.inventory.controller.admin;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.Result;
import com.mall.inventory.dto.AdminStockAdjustRequest;
import com.mall.inventory.dto.AdminStockCreateRequest;
import com.mall.inventory.dto.AdminStockDto;
import com.mall.inventory.dto.AdminStockUpdateRequest;
import com.mall.inventory.entity.InvStock;
import com.mall.product.feign.ProductFeignClient;
import com.mall.inventory.service.StockService;
import com.mall.product.entity.PmsSku;
import com.mall.product.entity.PmsSpu;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/inventory/stock")
@RequiredArgsConstructor
public class AdminStockController {

    private final StockService stockService;
    private final ProductFeignClient productFeignClient;

    @GetMapping("/page")
    public Result<Page<AdminStockDto>> page(@RequestParam(defaultValue = "1") int pageNum,
                                            @RequestParam(defaultValue = "10") int pageSize,
                                            @RequestParam(required = false) String keyword) {
        Page<InvStock> page = stockService.adminPage(pageNum, pageSize, keyword);
        List<AdminStockDto> records = page.getRecords().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
        Page<AdminStockDto> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(records);
        return Result.ok(result);
    }

    @PostMapping
    public Result<AdminStockDto> create(@RequestBody AdminStockCreateRequest request) {
        InvStock stock = stockService.adminCreate(request);
        return Result.ok(toDto(stock));
    }

    @PutMapping("/{id}")
    public Result<Boolean> update(@PathVariable Long id, @RequestBody AdminStockUpdateRequest request) {
        return Result.ok(stockService.adminUpdate(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.ok(stockService.adminDelete(id));
    }

    @PostMapping("/{id}/adjust")
    public Result<Boolean> adjust(@PathVariable Long id, @RequestBody AdminStockAdjustRequest request) {
        return Result.ok(stockService.adjustStock(id, request.getDelta()));
    }

    private AdminStockDto toDto(InvStock stock) {
        AdminStockDto dto = BeanUtil.copyProperties(stock, AdminStockDto.class);
        int sold = stock.getTotalStock() - stock.getAvailableStock() - stock.getLockedStock() - stock.getFrozenStock();
        dto.setSoldStock(Math.max(sold, 0));

        Result<PmsSku> skuResult = productFeignClient.getSkuById(stock.getSkuId());
        if (skuResult != null && skuResult.isSuccess() && skuResult.getData() != null) {
            PmsSku sku = skuResult.getData();
            dto.setSkuName(sku.getSkuName());
            dto.setSpuId(sku.getSpuId());
            if (dto.getSkuCode() == null) {
                dto.setSkuCode(sku.getSkuCode());
            }
            Result<PmsSpu> spuResult = productFeignClient.getSpuById(sku.getSpuId());
            if (spuResult != null && spuResult.isSuccess() && spuResult.getData() != null) {
                dto.setSpuName(spuResult.getData().getSpuName());
            }
        }
        return dto;
    }
}
