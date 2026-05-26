package com.mall.payment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.payment.entity.PayIdempotent;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PayIdempotentMapper extends BaseMapper<PayIdempotent> {
}
