package com.mall.inventory.controller;

import com.mall.common.result.Result;
import com.mall.inventory.entity.InvStock;
import com.mall.inventory.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/inventory/stock")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;

    @GetMapping("/{skuId}")
    public Result<InvStock> getStock(@PathVariable Long skuId) {
        return Result.ok(stockService.getBySkuId(skuId));
    }

    @GetMapping("/check/{skuId}")
    public Result<Boolean> checkStock(@PathVariable Long skuId,
                                       @RequestParam Integer quantity) {
        return Result.ok(stockService.checkStock(skuId, quantity));
    }

    @PostMapping("/lock")
    public Result<Boolean> lockStock(@RequestParam Long skuId,
                                      @RequestParam Integer quantity,
                                      @RequestParam Long orderId,
                                      @RequestParam(required = false) String xid) {
        return Result.ok(stockService.lockStock(skuId, quantity, orderId, xid));
    }

    @PostMapping("/release")
    public Result<Boolean> releaseStock(@RequestParam Long skuId,
                                         @RequestParam Integer quantity,
                                         @RequestParam Long orderId) {
        return Result.ok(stockService.releaseStock(skuId, quantity, orderId));
    }

    @PostMapping("/confirm")
    public Result<Boolean> confirmStock(@RequestParam Long skuId,
                                         @RequestParam Integer quantity,
                                         @RequestParam Long orderId) {
        return Result.ok(stockService.confirmStock(skuId, quantity, orderId));
    }
}
