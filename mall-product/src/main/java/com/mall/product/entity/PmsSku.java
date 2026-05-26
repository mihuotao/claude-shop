package com.mall.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("pms_sku")
public class PmsSku implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long spuId;
    private String skuCode;
    private String skuName;
    private BigDecimal price;
    private BigDecimal costPrice;
    private BigDecimal marketPrice;
    private String specs;
    private BigDecimal weight;
    private String mainImage;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
