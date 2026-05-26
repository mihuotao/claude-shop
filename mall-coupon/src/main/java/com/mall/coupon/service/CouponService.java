package com.mall.coupon.service;

import com.mall.coupon.entity.CpnTemplate;
import com.mall.coupon.entity.CpnUserCoupon;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.coupon.dto.AdminCouponTemplateRequest;

import java.math.BigDecimal;
import java.util.List;

public interface CouponService {
    CpnTemplate getTemplate(Long id);
    CpnUserCoupon receive(Long templateId, Long userId);
    List<CpnUserCoupon> listUserCoupons(Long userId, Integer status);
    BigDecimal useCoupon(Long userCouponId, Long orderId, String orderNo, BigDecimal orderAmount);
    void returnCoupon(Long userCouponId);
    Page<CpnTemplate> adminPage(int pageNum, int pageSize, String keyword, Integer status);
    CpnTemplate adminCreate(AdminCouponTemplateRequest request);
    boolean adminUpdate(Long id, AdminCouponTemplateRequest request);
    boolean adminDelete(Long id);
}
