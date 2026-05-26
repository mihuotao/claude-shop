package com.mall.inventory.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("inv_stock")
public class InvStock implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long skuId;
    private String skuCode;
    private Long warehouseId;
    private Integer totalStock;
    private Integer availableStock;
    private Integer lockedStock;
    private Integer frozenStock;
    private Integer minStock;
    @Version
    private Integer version;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
