
package com.jxust.grade.controller;

import com.jxust.grade.annotation.OperLog;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.R;
import com.jxust.grade.entity.TeachingClass;
import com.jxust.grade.mapper.TeacherMapper;
import com.jxust.grade.security.SecurityUtils;
import com.jxust.grade.service.TeachingClassService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/teaching-classes")
@RequiredArgsConstructor
public class TeachingClassController {

    private final TeachingClassService tcService;
    private final TeacherMapper teacherMapper;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public R<PageResult<TeachingClass>> page(@RequestParam(required = false) String keyword,
                                             @RequestParam(required = false) Long semesterId,
                                             @RequestParam(required = false) Long teacherId,
                                             @RequestParam(required = false) Long courseId,
                                             @RequestParam(required = false) Integer status,
                                             @RequestParam(defaultValue = "1") long page,
                                             @RequestParam(defaultValue = "10") long size) {
        if ("TEACHER".equals(SecurityUtils.getRole())) {
            var teacher = teacherMapper.selectByUserId(SecurityUtils.getUserId());
            if (teacher == null) {
                return R.ok(PageResult.of(java.util.Collections.emptyList(), 0, page, size));
            }
            teacherId = teacher.getId();
        }
        return R.ok(tcService.page(keyword, semesterId, teacherId, courseId, status, page, size));
    }

    @GetMapping("/available")
    @PreAuthorize("hasRole('STUDENT')")
    public R<PageResult<TeachingClass>> available(@RequestParam(required = false) String keyword,
                                                  @RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "9") long size) {
        return R.ok(tcService.availablePage(keyword, page, size));
    }

    @GetMapping("/{id}")
    public R<TeachingClass> detail(@PathVariable Long id) {
        return R.ok(tcService.detail(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "教学班管理", operation = "新增教学班")
    public R<Void> add(@RequestBody TeachingClass tc) {
        tcService.add(tc);
        return R.ok();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "教学班管理", operation = "修改教学班")
    public R<Void> update(@PathVariable Long id, @RequestBody TeachingClass tc) {
        tc.setId(id);
        tcService.update(tc);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "教学班管理", operation = "删除教学班")
    public R<Void> delete(@PathVariable Long id) {
        tcService.delete(id);
        return R.ok();
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "教学班管理", operation = "变更教学班状态")
    public R<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        tcService.updateStatus(id, body.get("status"));
        return R.ok();
    }
}
