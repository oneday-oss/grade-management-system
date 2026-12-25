
package com.jxust.grade.controller;

import com.jxust.grade.annotation.OperLog;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.R;
import com.jxust.grade.entity.Course;
import com.jxust.grade.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public R<PageResult<Course>> page(@RequestParam(required = false) String keyword,
                                      @RequestParam(required = false) Long collegeId,
                                      @RequestParam(required = false) String courseType,
                                      @RequestParam(defaultValue = "1") long page,
                                      @RequestParam(defaultValue = "10") long size) {
        return R.ok(courseService.page(keyword, collegeId, courseType, page, size));
    }

    @GetMapping("/options")
    public R<List<Course>> options() {
        return R.ok(courseService.options());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "课程管理", operation = "新增课程")
    public R<Void> add(@RequestBody Course course) {
        courseService.add(course);
        return R.ok();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "课程管理", operation = "修改课程")
    public R<Void> update(@PathVariable Long id, @RequestBody Course course) {
        course.setId(id);
        courseService.update(course);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "课程管理", operation = "删除课程")
    public R<Void> delete(@PathVariable Long id) {
        courseService.delete(id);
        return R.ok();
    }
}
