package com.mall.user.controller.admin;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.Result;
import com.mall.user.dto.AdminMemberCreateRequest;
import com.mall.user.dto.AdminMemberDto;
import com.mall.user.dto.AdminMemberUpdateRequest;
import com.mall.user.entity.UmsMember;
import com.mall.user.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/user")
@RequiredArgsConstructor
public class AdminMemberController {

    private final MemberService memberService;

    @GetMapping("/page")
    public Result<Page<AdminMemberDto>> page(@RequestParam(defaultValue = "1") int pageNum,
                                             @RequestParam(defaultValue = "10") int pageSize,
                                             @RequestParam(required = false) String keyword,
                                             @RequestParam(required = false) Integer status) {
        Page<UmsMember> page = memberService.adminPage(pageNum, pageSize, keyword, status);
        List<AdminMemberDto> records = page.getRecords().stream()
                .map(item -> BeanUtil.copyProperties(item, AdminMemberDto.class))
                .collect(Collectors.toList());

        Page<AdminMemberDto> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(records);
        return Result.ok(result);
    }

    @GetMapping("/{id}")
    public Result<AdminMemberDto> get(@PathVariable Long id) {
        UmsMember member = memberService.getById(id);
        return Result.ok(BeanUtil.copyProperties(member, AdminMemberDto.class));
    }

    @PostMapping
    public Result<AdminMemberDto> create(@RequestBody AdminMemberCreateRequest request) {
        UmsMember member = memberService.adminCreate(request);
        return Result.ok(BeanUtil.copyProperties(member, AdminMemberDto.class));
    }

    @PutMapping("/{id}")
    public Result<Boolean> update(@PathVariable Long id, @RequestBody AdminMemberUpdateRequest request) {
        return Result.ok(memberService.adminUpdate(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.ok(memberService.adminDelete(id));
    }
}
