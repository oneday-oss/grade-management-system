
package com.jxust.grade.controller;

import com.jxust.grade.annotation.OperLog;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.R;
import com.jxust.grade.entity.Clazz;
import com.jxust.grade.entity.College;
import com.jxust.grade.entity.Major;
import com.jxust.grade.entity.Semester;
import com.jxust.grade.service.BaseDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/base")
@RequiredArgsConstructor
public class BaseDataController {

    private final BaseDataService baseDataService;

    // ---------------- 学院 ----------------
    @GetMapping("/colleges")
    public R<List<College>> colleges() {
        return R.ok(baseDataService.listColleges());
    }

    @PostMapping("/colleges")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "基础数据", operation = "新增学院")
    public R<Void> addCollege(@RequestBody College college) {
        baseDataService.saveCollege(college);
        return R.ok();
    }

    @PutMapping("/colleges/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "基础数据", operation = "修改学院")
    public R<Void> updateCollege(@PathVariable Long id, @RequestBody College college) {
        college.setId(id);
        baseDataService.updateCollege(college);
        return R.ok();
    }

    @DeleteMapping("/colleges/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "基础数据", operation = "删除学院")
    public R<Void> deleteCollege(@PathVariable Long id) {
        baseDataService.deleteCollege(id);
        return R.ok();
    }

    // ---------------- 专业 ----------------
    @GetMapping("/majors")
    public R<List<Major>> majors(@RequestParam(required = false) Long collegeId) {
        return R.ok(baseDataService.listMajors(collegeId));
    }

    @PostMapping("/majors")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "基础数据", operation = "新增专业")
    public R<Void> addMajor(@RequestBody Major major) {
        baseDataService.saveMajor(major);
        return R.ok();
    }

    @PutMapping("/majors/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "基础数据", operation = "修改专业")
    public R<Void> updateMajor(@PathVariable Long id, @RequestBody Major major) {
        major.setId(id);
        baseDataService.updateMajor(major);
        return R.ok();
    }

    @DeleteMapping("/majors/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "基础数据", operation = "删除专业")
    public R<Void> deleteMajor(@PathVariable Long id) {
        baseDataService.deleteMajor(id);
        return R.ok();
    }

    // ---------------- 班级 ----------------
    @GetMapping("/classes")
    @PreAuthorize("hasRole('ADMIN')")
    public R<PageResult<Clazz>> classes(@RequestParam(required = false) String keyword,
                                        @RequestParam(required = false) Long majorId,
                                        @RequestParam(required = false) Long collegeId,
                                        @RequestParam(defaultValue = "1") long page,
                                        @RequestParam(defaultValue = "10") long size) {
        return R.ok(baseDataService.classPage(keyword, majorId, collegeId, page, size));
    }

    @GetMapping("/classes/options")
    public R<List<Clazz>> classOptions(@RequestParam(required = false) Long majorId,
                                       @RequestParam(required = false) Long collegeId) {
        return R.ok(baseDataService.classList(majorId, collegeId));
    }

    @PostMapping("/classes")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "基础数据", operation = "新增班级")
    public R<Void> addClass(@RequestBody Clazz clazz) {
        baseDataService.saveClazz(clazz);
        return R.ok();
    }

    @PutMapping("/classes/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "基础数据", operation = "修改班级")
    public R<Void> updateClass(@PathVariable Long id, @RequestBody Clazz clazz) {
        clazz.setId(id);
        baseDataService.updateClazz(clazz);
        return R.ok();
    }

    @DeleteMapping("/classes/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "基础数据", operation = "删除班级")
    public R<Void> deleteClass(@PathVariable Long id) {
        baseDataService.deleteClazz(id);
        return R.ok();
    }

    // ---------------- 学期 ----------------
    @GetMapping("/semesters")
    public R<List<Semester>> semesters() {
        return R.ok(baseDataService.listSemesters());
    }

    @PostMapping("/semesters")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "基础数据", operation = "新增学期")
    public R<Void> addSemester(@RequestBody Semester semester) {
        baseDataService.saveSemester(semester);
        return R.ok();
    }

    @PutMapping("/semesters/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "基础数据", operation = "修改学期")
    public R<Void> updateSemester(@PathVariable Long id, @RequestBody Semester semester) {
        semester.setId(id);
        baseDataService.updateSemester(semester);
        return R.ok();
    }

    @DeleteMapping("/semesters/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "基础数据", operation = "删除学期")
    public R<Void> deleteSemester(@PathVariable Long id) {
        baseDataService.deleteSemester(id);
        return R.ok();
    }

    @PutMapping("/semesters/{id}/current")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "基础数据", operation = "设置当前学期")
    public R<Void> setCurrentSemester(@PathVariable Long id) {
        baseDataService.setCurrentSemester(id);
        return R.ok();
    }
}
