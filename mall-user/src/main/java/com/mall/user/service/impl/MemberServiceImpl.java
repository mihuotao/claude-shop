package com.mall.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.exception.BaseException;
import com.mall.common.result.ResultCode;
import com.mall.user.dto.AdminMemberCreateRequest;
import com.mall.user.dto.AdminMemberUpdateRequest;
import com.mall.user.dto.MemberRegisterRequest;
import com.mall.user.entity.UmsIntegrationLog;
import com.mall.user.entity.UmsMember;
import com.mall.user.mapper.UmsIntegrationLogMapper;
import com.mall.user.mapper.UmsMemberMapper;
import com.mall.user.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MemberServiceImpl extends ServiceImpl<UmsMemberMapper, UmsMember> implements MemberService {

    private final UmsMemberMapper memberMapper;
    private final UmsIntegrationLogMapper integrationLogMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public boolean updateById(UmsMember member) {
        return super.updateById(member);
    }

    @Override
    public UmsMember getById(Long id) {
        UmsMember member = memberMapper.selectById(id);
        if (member == null) throw new BaseException(ResultCode.NOT_FOUND, "用户不存在");
        return member;
    }

    @Override
    public UmsMember getByUsername(String username) {
        return memberMapper.selectOne(new LambdaQueryWrapper<UmsMember>()
                .eq(UmsMember::getUsername, username));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(MemberRegisterRequest request) {
        UmsMember exist = getByUsername(request.getUsername());
        if (exist != null) throw new BaseException(ResultCode.FAIL, "用户名已存在");

        UmsMember member = BeanUtil.copyProperties(request, UmsMember.class);
        member.setPassword(passwordEncoder.encode(member.getPassword()));
        member.setLevelId(1L);
        member.setStatus(1);
        memberMapper.insert(member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateIntegration(Long memberId, Integer changeType, Integer changeValue, String remark) {
        UmsMember member = memberMapper.selectById(memberId);
        if (member == null) throw new BaseException(ResultCode.NOT_FOUND, "用户不存在");

        UmsIntegrationLog log = new UmsIntegrationLog();
        log.setMemberId(memberId);
        log.setChangeType(changeType);
        log.setChangeValue(changeValue);
        log.setRemark(remark);
        integrationLogMapper.insert(log);

        if (changeType == 1) {
            member.setIntegration(member.getIntegration() + changeValue);
        } else {
            member.setIntegration(Math.max(0, member.getIntegration() - changeValue));
        }
        memberMapper.updateById(member);
    }

    @Override
    public Page<UmsMember> page(int pageNum, int pageSize) {
        return memberMapper.selectPage(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<UmsMember>().orderByDesc(UmsMember::getCreateTime));
    }

    @Override
    public Page<UmsMember> adminPage(int pageNum, int pageSize, String keyword, Integer status) {
        LambdaQueryWrapper<UmsMember> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(UmsMember::getUsername, keyword)
                    .or().like(UmsMember::getNickname, keyword)
                    .or().like(UmsMember::getPhone, keyword)
                    .or().like(UmsMember::getEmail, keyword));
        }
        if (status != null) {
            wrapper.eq(UmsMember::getStatus, status);
        }
        wrapper.orderByDesc(UmsMember::getCreateTime);
        return memberMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UmsMember adminCreate(AdminMemberCreateRequest request) {
        if (StrUtil.isBlank(request.getUsername())) {
            throw new BaseException(ResultCode.PARAM_MISSING, "用户名不能为空");
        }
        if (StrUtil.isBlank(request.getPassword())) {
            throw new BaseException(ResultCode.PARAM_MISSING, "密码不能为空");
        }
        UmsMember exist = getByUsername(request.getUsername());
        if (exist != null) throw new BaseException(ResultCode.FAIL, "用户名已存在");

        UmsMember member = BeanUtil.copyProperties(request, UmsMember.class);
        member.setPassword(passwordEncoder.encode(request.getPassword()));
        member.setLevelId(1L);
        if (member.getStatus() == null) {
            member.setStatus(1);
        }
        memberMapper.insert(member);
        return member;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean adminUpdate(Long id, AdminMemberUpdateRequest request) {
        UmsMember member = memberMapper.selectById(id);
        if (member == null) throw new BaseException(ResultCode.NOT_FOUND, "用户不存在");

        if (StrUtil.isNotBlank(request.getPassword())) {
            member.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        if (request.getNickname() != null) {
            member.setNickname(request.getNickname());
        }
        if (request.getPhone() != null) {
            member.setPhone(request.getPhone());
        }
        if (request.getEmail() != null) {
            member.setEmail(request.getEmail());
        }
        if (request.getStatus() != null) {
            member.setStatus(request.getStatus());
        }
        return memberMapper.updateById(member) > 0;
    }

    @Override
    public boolean adminDelete(Long id) {
        return memberMapper.deleteById(id) > 0;
    }
}
