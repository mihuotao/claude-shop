package com.mall.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("pms_spu")
public class PmsSpu implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String spuCode;
    private String spuName;
    private Long categoryId;
    private Long brandId;
    private String description;
    private String mainImage;
    private Integer sales;
    private Integer status;
    @TableLogic
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
