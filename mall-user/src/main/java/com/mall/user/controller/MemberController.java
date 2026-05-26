package com.mall.user.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.result.Result;
import com.mall.user.entity.UmsMember;
import com.mall.user.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user/member")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @GetMapping("/{id}")
    public Result<UmsMember> getById(@PathVariable Long id) {
        return Result.ok(memberService.getById(id));
    }

    @GetMapping("/page")
    public Result<Page<UmsMember>> page(@RequestParam(defaultValue = "1") int pageNum,
                                         @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(memberService.page(pageNum, pageSize));
    }
}
