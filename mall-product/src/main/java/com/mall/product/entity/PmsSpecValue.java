package com.mall.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("pms_spec_value")
public class PmsSpecValue implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long specId;
    private String specValue;
    private Integer sortOrder;
}
