package com.mall.user.controller;

import com.mall.common.result.Result;
import com.mall.user.entity.UmsMember;
import com.mall.user.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final MemberService memberService;

    @GetMapping("/{memberId}")
    public Result<Map<String, Object>> getProfile(@PathVariable("memberId") Long memberId) {
        UmsMember member = memberService.getById(memberId);
        if (member == null) {
            return Result.fail("用户不存在");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("id", member.getId());
        data.put("username", member.getUsername());
        data.put("nickname", member.getNickname());
        data.put("phone", member.getPhone());
        data.put("email", member.getEmail());
        data.put("avatar", member.getAvatar());
        data.put("gender", member.getGender());
        data.put("birthday", member.getBirthday());
        data.put("levelId", member.getLevelId());
        data.put("integration", member.getIntegration() != null ? member.getIntegration() : 0);
        data.put("balance", member.getBalance() != null ? member.getBalance() : BigDecimal.ZERO);
        data.put("status", member.getStatus());
        data.put("createTime", member.getCreateTime());

        return Result.ok(data);
    }

    @PutMapping("/update")
    public Result<Void> updateProfile(@RequestBody UmsMember member) {
        memberService.updateById(member);
        return Result.ok();
    }
}
