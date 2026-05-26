package com.mall.order.feign;

import com.mall.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "mall-order", path = "/order")
public interface OrderFeignClient {

    @GetMapping("/{id}")
    Result<?> getOrderById(@PathVariable("id") Long id);
}
