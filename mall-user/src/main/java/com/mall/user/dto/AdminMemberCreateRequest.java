package com.mall.user.dto;

import lombok.Data;

@Data
public class AdminMemberCreateRequest {
    private String username;
    private String password;
    private String nickname;
    private String phone;
    private String email;
    private Integer status;
}
