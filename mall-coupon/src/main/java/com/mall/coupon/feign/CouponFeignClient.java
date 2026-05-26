package com.mall.coupon.feign;

import com.mall.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@FeignClient(name = "mall-coupon", path = "/coupon")
public interface CouponFeignClient {

    @PostMapping("/use")
    Result<BigDecimal> useCoupon(@RequestParam("userCouponId") Long userCouponId,
                                  @RequestParam("orderId") Long orderId,
                                  @RequestParam("orderNo") String orderNo,
                                  @RequestParam("orderAmount") BigDecimal orderAmount);

    @PostMapping("/return/{userCouponId}")
    Result<Void> returnCoupon(@PathVariable("userCouponId") Long userCouponId);
}
