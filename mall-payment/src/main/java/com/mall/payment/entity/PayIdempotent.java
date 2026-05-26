package com.mall.payment.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("pay_idempotent")
public class PayIdempotent implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String idempotentKey;
    private String bizType;
    private Integer status;
    private String resultData;
    private LocalDateTime createTime;
}
