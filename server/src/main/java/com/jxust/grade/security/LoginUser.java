package com.jxust.grade.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录态用户信息，作为 SecurityContext 中的 principal
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginUser {

    private Long userId;
    private String username;
    private String password;
    private String realName;
    private String roleCode;
    private Integer status;
}
