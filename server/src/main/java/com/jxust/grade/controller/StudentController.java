
package com.jxust.grade.controller;

import com.jxust.grade.annotation.OperLog;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.R;
import com.jxust.grade.entity.Student;
import com.jxust.grade.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public R<PageResult<Student>> page(@RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) Long classId,
                                       @RequestParam(required = false) Long majorId,
                                       @RequestParam(required = false) Long collegeId,
                                       @RequestParam(defaultValue = "1") long page,
                                       @RequestParam(defaultValue = "10") long size) {
        return R.ok(studentService.page(keyword, classId, majorId, collegeId, page, size));
    }

    @GetMapping("/options")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public R<List<Student>> options(@RequestParam(required = false) Long classId) {
        return R.ok(studentService.listByClass(classId));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "学生管理", operation = "新增学生")
    public R<Void> add(@RequestBody Student student) {
        studentService.add(student);
        return R.ok();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "学生管理", operation = "修改学生")
    public R<Void> update(@PathVariable Long id, @RequestBody Student student) {
        student.setId(id);
        studentService.update(student);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "学生管理", operation = "删除学生")
    public R<Void> delete(@PathVariable Long id) {
        studentService.delete(id);
        return R.ok();
    }

    @PutMapping("/{id}/reset-password")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "学生管理", operation = "重置学生密码")
    public R<Void> resetPassword(@PathVariable Long id) {
        studentService.resetPassword(id);
        return R.ok("密码已重置为 123456", null);
    }
}
