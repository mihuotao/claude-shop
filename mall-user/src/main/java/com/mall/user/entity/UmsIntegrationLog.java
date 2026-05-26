package com.mall.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("ums_integration_log")
public class UmsIntegrationLog implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long memberId;
    private Integer changeType;
    private Integer changeValue;
    private String remark;
    private LocalDateTime createTime;
}
