package com.mall.payment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("pay_refund")
public class PayRefund implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String refundNo;
    private String payNo;
    private String orderNo;
    private Long memberId;
    private BigDecimal refundAmount;
    private String refundReason;
    private Integer refundStatus;
    private String tradeNo;
    private String callbackData;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
