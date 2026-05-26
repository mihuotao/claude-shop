package com.mall.product.feign;

import com.mall.common.result.Result;
import com.mall.product.entity.PmsSku;
import com.mall.product.entity.PmsSpu;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "mall-product", path = "/product")
public interface ProductFeignClient {

    @GetMapping("/sku/{id}")
    Result<PmsSku> getSkuById(@PathVariable("id") Long id);

    @GetMapping("/sku/code/{skuCode}")
    Result<PmsSku> getSkuByCode(@PathVariable("skuCode") String skuCode);

    @GetMapping("/sku/spu/{spuId}")
    Result<List<PmsSku>> listSkuBySpuId(@PathVariable("spuId") Long spuId);

    @GetMapping("/spu/{id}")
    Result<PmsSpu> getSpuById(@PathVariable("id") Long id);
}
