package com.mall.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("ums_member_level")
public class UmsMemberLevel implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String levelName;
    private String levelCode;
    private BigDecimal discount;
    private Integer minPoint;
    private Integer maxPoint;
    private Integer sort;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
