package com.jxust.grade.vo;

import lombok.Data;

@Data
public class LoginVO {

    private String token;
    private Long userId;
    private String username;
    private String realName;
    private String roleCode;
    private String roleName;
    private String phone;
    private String email;
    private Long bizId;
}
