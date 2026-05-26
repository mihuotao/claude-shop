package com.mall.coupon.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AdminCouponTemplateRequest {
    private String name;
    private Integer type;
    private BigDecimal faceValue;
    private BigDecimal threshold;
    private BigDecimal maxDiscount;
    private Integer totalQuantity;
    private Integer perUserLimit;
    private Integer validDays;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
}
