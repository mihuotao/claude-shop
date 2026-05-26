package com.mall.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("pms_spec")
public class PmsSpec implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long spuId;
    private String specName;
    private Integer sortOrder;
}
