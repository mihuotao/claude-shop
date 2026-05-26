package com.mall.seckill.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.seckill.dto.AdminSeckillDto;
import com.mall.seckill.dto.AdminSeckillRequest;

public interface AdminSeckillService {
    Page<AdminSeckillDto> page(int pageNum, int pageSize, String keyword);
    AdminSeckillDto create(AdminSeckillRequest request);
    boolean update(Long id, AdminSeckillRequest request);
    boolean delete(Long id);
}
