package com.mall.coupon.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.coupon.entity.CpnTemplate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface CpnTemplateMapper extends BaseMapper<CpnTemplate> {

    @Update("UPDATE cpn_template SET issued_quantity = issued_quantity + 1 " +
            "WHERE id = #{id} AND issued_quantity < total_quantity")
    int incrIssuedQuantity(Long id);
}
