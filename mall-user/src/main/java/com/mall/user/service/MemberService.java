package com.mall.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.user.dto.AdminMemberCreateRequest;
import com.mall.user.dto.AdminMemberUpdateRequest;
import com.mall.user.dto.MemberRegisterRequest;
import com.mall.user.entity.UmsMember;

public interface MemberService {
    UmsMember getById(Long id);
    UmsMember getByUsername(String username);
    void register(MemberRegisterRequest request);
    boolean updateById(UmsMember member);
    void updateIntegration(Long memberId, Integer changeType, Integer changeValue, String remark);
    Page<UmsMember> page(int pageNum, int pageSize);
    Page<UmsMember> adminPage(int pageNum, int pageSize, String keyword, Integer status);
    UmsMember adminCreate(AdminMemberCreateRequest request);
    boolean adminUpdate(Long id, AdminMemberUpdateRequest request);
    boolean adminDelete(Long id);
}
