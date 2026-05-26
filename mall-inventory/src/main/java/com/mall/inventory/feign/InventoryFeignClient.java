package com.mall.inventory.feign;

import com.mall.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "mall-inventory", path = "/inventory")
public interface InventoryFeignClient {

    @GetMapping("/stock/{skuId}")
    Result<?> getStock(@PathVariable("skuId") Long skuId);

    @GetMapping("/stock/check/{skuId}")
    Result<Boolean> checkStock(@PathVariable("skuId") Long skuId, @RequestParam("quantity") Integer quantity);

    @PostMapping("/stock/lock")
    Result<Boolean> lockStock(@RequestParam("skuId") Long skuId,
                               @RequestParam("quantity") Integer quantity,
                               @RequestParam("orderId") Long orderId,
                               @RequestParam("xid") String xid);

    @PostMapping("/stock/release")
    Result<Boolean> releaseStock(@RequestParam("skuId") Long skuId,
                                  @RequestParam("quantity") Integer quantity,
                                  @RequestParam("orderId") Long orderId);

    @PostMapping("/stock/confirm")
    Result<Boolean> confirmStock(@RequestParam("skuId") Long skuId,
                                  @RequestParam("quantity") Integer quantity,
                                  @RequestParam("orderId") Long orderId);
}
