package com.mall.coupon.controller.admin;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.Result;
import com.mall.coupon.dto.AdminCouponTemplateDto;
import com.mall.coupon.dto.AdminCouponTemplateRequest;
import com.mall.coupon.entity.CpnTemplate;
import com.mall.coupon.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/coupon/template")
@RequiredArgsConstructor
public class AdminCouponController {

    private final CouponService couponService;

    @GetMapping("/page")
    public Result<Page<AdminCouponTemplateDto>> page(@RequestParam(defaultValue = "1") int pageNum,
                                                     @RequestParam(defaultValue = "10") int pageSize,
                                                     @RequestParam(required = false) String keyword,
                                                     @RequestParam(required = false) Integer status) {
        Page<CpnTemplate> page = couponService.adminPage(pageNum, pageSize, keyword, status);
        List<AdminCouponTemplateDto> records = page.getRecords().stream()
                .map(item -> BeanUtil.copyProperties(item, AdminCouponTemplateDto.class))
                .collect(Collectors.toList());
        Page<AdminCouponTemplateDto> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(records);
        return Result.ok(result);
    }

    @GetMapping("/{id}")
    public Result<AdminCouponTemplateDto> get(@PathVariable Long id) {
        CpnTemplate template = couponService.getTemplate(id);
        return Result.ok(BeanUtil.copyProperties(template, AdminCouponTemplateDto.class));
    }

    @PostMapping
    public Result<AdminCouponTemplateDto> create(@RequestBody AdminCouponTemplateRequest request) {
        CpnTemplate template = couponService.adminCreate(request);
        return Result.ok(BeanUtil.copyProperties(template, AdminCouponTemplateDto.class));
    }

    @PutMapping("/{id}")
    public Result<Boolean> update(@PathVariable Long id, @RequestBody AdminCouponTemplateRequest request) {
        return Result.ok(couponService.adminUpdate(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.ok(couponService.adminDelete(id));
    }
}
