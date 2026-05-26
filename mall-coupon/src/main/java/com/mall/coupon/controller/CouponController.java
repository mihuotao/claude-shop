package com.mall.coupon.controller;

import com.mall.common.context.RequestContext;
import com.mall.common.result.Result;
import com.mall.coupon.entity.CpnTemplate;
import com.mall.coupon.entity.CpnUserCoupon;
import com.mall.coupon.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/coupon")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    @GetMapping("/template/{id}")
    public Result<CpnTemplate> getTemplate(@PathVariable Long id) {
        return Result.ok(couponService.getTemplate(id));
    }

    @PostMapping("/receive/{templateId}")
    public Result<CpnUserCoupon> receive(@PathVariable Long templateId) {
        return Result.ok(couponService.receive(templateId, RequestContext.getUserId()));
    }

    @GetMapping("/list")
    public Result<List<CpnUserCoupon>> list(@RequestParam(required = false) Integer status) {
        return Result.ok(couponService.listUserCoupons(RequestContext.getUserId(), status));
    }

    @PostMapping("/use")
    public Result<BigDecimal> use(@RequestParam Long userCouponId,
                                   @RequestParam Long orderId,
                                   @RequestParam String orderNo,
                                   @RequestParam BigDecimal orderAmount) {
        return Result.ok(couponService.useCoupon(userCouponId, orderId, orderNo, orderAmount));
    }

    @PostMapping("/return/{userCouponId}")
    public Result<Void> returnCoupon(@PathVariable Long userCouponId) {
        couponService.returnCoupon(userCouponId);
        return Result.ok();
    }
}
