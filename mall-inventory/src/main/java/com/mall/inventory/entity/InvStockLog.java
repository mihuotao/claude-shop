package com.mall.inventory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("inv_stock_log")
public class InvStockLog implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long skuId;
    private Long orderId;
    private Integer changeType;
    private Integer changeQuantity;
    private Integer beforeStock;
    private Integer afterStock;
    private String remark;
    private String operator;
    private LocalDateTime createTime;
}
