package com.mall.payment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("pay_record")
public class PayRecord implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String payNo;
    private String orderNo;
    private Long orderId;
    private Long memberId;
    private BigDecimal payAmount;
    private Integer payType;
    private Integer payStatus;
    private String tradeNo;
    private String callbackData;
    private LocalDateTime callbackTime;
    private BigDecimal refundAmount;
    private LocalDateTime refundTime;
    private String refundReason;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
