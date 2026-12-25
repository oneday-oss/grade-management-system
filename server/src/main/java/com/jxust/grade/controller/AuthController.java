
package com.jxust.grade.controller;

import com.jxust.grade.annotation.OperLog;
import com.jxust.grade.common.R;
import com.jxust.grade.dto.LoginDTO;
import com.jxust.grade.dto.PasswordDTO;
import com.jxust.grade.service.AuthService;
import com.jxust.grade.vo.CaptchaVO;
import com.jxust.grade.vo.LoginVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @GetMapping("/captcha")
    public R<CaptchaVO> captcha() {
        return R.ok(authService.captcha());
    }

    @PostMapping("/login")
    @OperLog(module = "认证管理", operation = "用户登录")
    public R<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return R.ok("登录成功", authService.login(dto));
    }

    @PostMapping("/logout")
    @OperLog(module = "认证管理", operation = "退出登录")
    public R<Void> logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        authService.logout(authorization);
        return R.ok();
    }

    @GetMapping("/info")
    public R<LoginVO> info() {
        return R.ok(authService.currentUser());
    }

    @PutMapping("/password")
    @OperLog(module = "个人中心", operation = "修改密码")
    public R<Void> changePassword(@Valid @RequestBody PasswordDTO dto) {
        authService.changePassword(dto);
        return R.ok("密码修改成功", null);
    }
}
