
package com.jxust.grade.controller;

import com.jxust.grade.annotation.OperLog;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.R;
import com.jxust.grade.entity.Teacher;
import com.jxust.grade.service.TeacherService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teachers")
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherService teacherService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public R<PageResult<Teacher>> page(@RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) Long collegeId,
                                       @RequestParam(defaultValue = "1") long page,
                                       @RequestParam(defaultValue = "10") long size) {
        return R.ok(teacherService.page(keyword, collegeId, page, size));
    }

    @GetMapping("/options")
    @PreAuthorize("hasRole('ADMIN')")
    public R<List<Teacher>> options() {
        return R.ok(teacherService.listAll());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "教师管理", operation = "新增教师")
    public R<Void> add(@RequestBody Teacher teacher) {
        teacherService.add(teacher);
        return R.ok();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "教师管理", operation = "修改教师")
    public R<Void> update(@PathVariable Long id, @RequestBody Teacher teacher) {
        teacher.setId(id);
        teacherService.update(teacher);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "教师管理", operation = "删除教师")
    public R<Void> delete(@PathVariable Long id) {
        teacherService.delete(id);
        return R.ok();
    }

    @PutMapping("/{id}/reset-password")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "教师管理", operation = "重置教师密码")
    public R<Void> resetPassword(@PathVariable Long id) {
        teacherService.resetPassword(id);
        return R.ok("密码已重置为 123456", null);
    }
}
