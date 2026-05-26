package com.mall.auth.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.auth.dto.LoginRequest;
import com.mall.auth.dto.LoginResponse;
import com.mall.auth.dto.RegisterRequest;
import com.mall.auth.entity.AuthUser;
import com.mall.auth.entity.AuthUserRole;
import com.mall.auth.mapper.AuthUserMapper;
import com.mall.auth.mapper.AuthUserRoleMapper;
import com.mall.auth.service.AuthService;
import com.mall.common.exception.BaseException;
import com.mall.common.result.ResultCode;
import com.mall.common.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthUserMapper authUserMapper;
    private final AuthUserRoleMapper authUserRoleMapper;
    private final StringRedisTemplate stringRedisTemplate;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public LoginResponse login(LoginRequest request) {
        AuthUser user = authUserMapper.selectOne(new LambdaQueryWrapper<AuthUser>()
                .eq(AuthUser::getUsername, request.getUsername()));
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BaseException(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }
        if (user.getStatus() == 0) {
            throw new BaseException(ResultCode.FORBIDDEN, "账号已被禁用");
        }

        String token = JwtUtils.generateToken(user.getId(), user.getUsername());
        List<String> roles = authUserMapper.selectRolesByUserId(user.getId());
        List<String> perms = authUserMapper.selectPermsByUserId(user.getId());

        stringRedisTemplate.opsForValue().set("token:" + token, "1", 7, TimeUnit.DAYS);

        user.setLastLogin(LocalDateTime.now());
        authUserMapper.updateById(user);

        return LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .roles(roles)
                .permissions(perms)
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterRequest request) {
        Long count = authUserMapper.selectCount(new LambdaQueryWrapper<AuthUser>()
                .eq(AuthUser::getUsername, request.getUsername()));
        if (count > 0) {
            throw new BaseException(ResultCode.FAIL, "用户名已存在");
        }

        AuthUser user = BeanUtil.copyProperties(request, AuthUser.class);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus(1);
        authUserMapper.insert(user);

        AuthUserRole userRole = new AuthUserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId(3L); // 默认普通用户角色
        authUserRoleMapper.insert(userRole);
    }

    @Override
    public LoginResponse refresh(String token) {
        if (!JwtUtils.validate(token)) {
            throw new BaseException(ResultCode.UNAUTHORIZED, "token 无效或已过期");
        }
        Long userId = JwtUtils.getUserId(token);
        AuthUser user = authUserMapper.selectById(userId);
        if (user == null) {
            throw new BaseException(ResultCode.UNAUTHORIZED, "用户不存在");
        }

        stringRedisTemplate.delete("token:" + token);
        String newToken = JwtUtils.generateToken(user.getId(), user.getUsername());
        stringRedisTemplate.opsForValue().set("token:" + newToken, "1", 7, TimeUnit.DAYS);

        List<String> roles = authUserMapper.selectRolesByUserId(userId);
        List<String> perms = authUserMapper.selectPermsByUserId(userId);

        return LoginResponse.builder()
                .token(newToken)
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .roles(roles)
                .permissions(perms)
                .build();
    }

    @Override
    public void logout(String token) {
        stringRedisTemplate.delete("token:" + token);
    }
}
