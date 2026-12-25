
package com.jxust.grade.controller;

import com.jxust.grade.annotation.OperLog;
import com.jxust.grade.annotation.RepeatSubmit;
import com.jxust.grade.common.R;
import com.jxust.grade.entity.CourseSelection;
import com.jxust.grade.service.SelectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/selections")
@RequiredArgsConstructor
public class SelectionController {

    private final SelectionService selectionService;

    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public R<List<CourseSelection>> my(@RequestParam(required = false) Long semesterId,
                                       @RequestParam(required = false) String keyword) {
        return R.ok(selectionService.mySelections(semesterId, keyword));
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    @RepeatSubmit
    @OperLog(module = "选课管理", operation = "学生选课")
    public R<Void> select(@RequestBody Map<String, Long> body) {
        selectionService.select(body.get("teachingClassId"));
        return R.ok("选课成功", null);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('STUDENT')")
    @OperLog(module = "选课管理", operation = "学生退课")
    public R<Void> drop(@PathVariable Long id) {
        selectionService.drop(id);
        return R.ok("退选成功", null);
    }
}
