
package com.jxust.grade.controller;

import com.jxust.grade.annotation.OperLog;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.R;
import com.jxust.grade.entity.SysOperLog;
import com.jxust.grade.entity.SysUser;
import com.jxust.grade.service.LogService;
import com.jxust.grade.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SystemController {

    private final LogService logService;
    private final UserService userService;

    @GetMapping("/logs")
    @PreAuthorize("hasRole('ADMIN')")
    public R<PageResult<SysOperLog>> logs(@RequestParam(required = false) String keyword,
                                          @RequestParam(defaultValue = "1") long page,
                                          @RequestParam(defaultValue = "10") long size) {
        return R.ok(logService.page(keyword, page, size));
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public R<PageResult<SysUser>> users(@RequestParam(required = false) String keyword,
                                        @RequestParam(required = false) Long roleId,
                                        @RequestParam(defaultValue = "1") long page,
                                        @RequestParam(defaultValue = "10") long size) {
        return R.ok(userService.page(keyword, roleId, page, size));
    }

    @PutMapping("/users/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "系统管理", operation = "启用/禁用用户")
    public R<Void> toggleStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.toggleStatus(id, status);
        return R.ok();
    }

    @PutMapping("/users/{id}/reset-password")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "系统管理", operation = "重置用户密码")
    public R<Void> resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return R.ok("密码已重置为 123456", null);
    }
}
