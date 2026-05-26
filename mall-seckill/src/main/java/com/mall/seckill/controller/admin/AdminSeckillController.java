package com.mall.seckill.controller.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.Result;
import com.mall.seckill.dto.AdminSeckillDto;
import com.mall.seckill.dto.AdminSeckillRequest;
import com.mall.seckill.service.AdminSeckillService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/seckill/activity")
@RequiredArgsConstructor
public class AdminSeckillController {

    private final AdminSeckillService adminSeckillService;

    @GetMapping("/page")
    public Result<Page<AdminSeckillDto>> page(@RequestParam(defaultValue = "1") int pageNum,
                                              @RequestParam(defaultValue = "10") int pageSize,
                                              @RequestParam(required = false) String keyword) {
        return Result.ok(adminSeckillService.page(pageNum, pageSize, keyword));
    }

    @PostMapping
    public Result<AdminSeckillDto> create(@RequestBody AdminSeckillRequest request) {
        return Result.ok(adminSeckillService.create(request));
    }

    @PutMapping("/{id}")
    public Result<Boolean> update(@PathVariable Long id, @RequestBody AdminSeckillRequest request) {
        return Result.ok(adminSeckillService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.ok(adminSeckillService.delete(id));
    }
}
