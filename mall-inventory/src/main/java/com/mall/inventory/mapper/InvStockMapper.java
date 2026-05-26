package com.mall.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.mall.inventory.entity.InvStock;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface InvStockMapper extends BaseMapper<InvStock> {

    @Update("UPDATE inv_stock SET available_stock = available_stock - #{quantity}, " +
            "locked_stock = locked_stock + #{quantity}, version = version + 1 " +
            "WHERE sku_id = #{skuId} AND version = #{version} AND available_stock >= #{quantity}")
    int lockStock(Long skuId, Integer quantity, Integer version);

    @Update("UPDATE inv_stock SET available_stock = available_stock + #{quantity}, " +
            "locked_stock = locked_stock - #{quantity}, version = version + 1 " +
            "WHERE sku_id = #{skuId} AND version = #{version} AND locked_stock >= #{quantity}")
    int releaseLockedStock(Long skuId, Integer quantity, Integer version);

    @Update("UPDATE inv_stock SET locked_stock = locked_stock - #{quantity}, " +
            "version = version + 1 WHERE sku_id = #{skuId} AND version = #{version} AND locked_stock >= #{quantity}")
    int confirmStock(Long skuId, Integer quantity, Integer version);

    @Update("UPDATE inv_stock SET available_stock = available_stock + #{quantity}, " +
            "version = version + 1 WHERE sku_id = #{skuId} AND version = #{version}")
    int addStock(Long skuId, Integer quantity, Integer version);

    @Update("UPDATE inv_stock SET total_stock = total_stock + #{delta}, " +
            "available_stock = available_stock + #{delta}, version = version + 1 " +
            "WHERE id = #{id} AND version = #{version} AND total_stock + #{delta} >= 0 " +
            "AND available_stock + #{delta} >= 0")
    int adjustStockById(Long id, Integer delta, Integer version);
}
