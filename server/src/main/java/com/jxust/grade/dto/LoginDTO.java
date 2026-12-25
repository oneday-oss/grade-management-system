package com.jxust.grade.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginDTO {

    @NotBlank(message = "请输入账号")
    private String username;

    @NotBlank(message = "请输入密码")
    private String password;

    @NotBlank(message = "验证码标识不能为空")
    private String captchaUuid;

    @NotBlank(message = "请输入验证码")
    private String captchaCode;
}
