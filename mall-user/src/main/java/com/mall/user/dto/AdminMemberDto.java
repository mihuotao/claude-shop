package com.mall.user.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminMemberDto {
    private Long id;
    private String username;
    private String nickname;
    private String phone;
    private String email;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime lastLoginTime;
}
