package com.mall.coupon.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("cpn_user_coupon")
public class CpnUserCoupon implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long templateId;
    private Long userId;
    private String couponCode;
    private BigDecimal discountValue;
    private BigDecimal minSpend;
    private Integer status;
    private Long orderId;
    private LocalDateTime usedTime;
    private LocalDateTime expireTime;
    private LocalDateTime receiveTime;
}
