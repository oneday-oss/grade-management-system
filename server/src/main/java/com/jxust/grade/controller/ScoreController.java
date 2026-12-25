
package com.jxust.grade.controller;

import com.jxust.grade.annotation.OperLog;
import com.jxust.grade.annotation.RepeatSubmit;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.R;
import com.jxust.grade.dto.ScoreAuditDTO;
import com.jxust.grade.dto.ScoreBatchDTO;
import com.jxust.grade.entity.ScoreRecord;
import com.jxust.grade.service.ScoreService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/scores")
@RequiredArgsConstructor
public class ScoreController {

    private final ScoreService scoreService;

    @GetMapping("/class/{tcId}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public R<List<ScoreRecord>> classScores(@PathVariable Long tcId) {
        return R.ok(scoreService.classScores(tcId));
    }

    @PostMapping("/batch")
    @PreAuthorize("hasRole('TEACHER')")
    @RepeatSubmit
    @OperLog(module = "成绩管理", operation = "保存成绩草稿")
    public R<Void> saveBatch(@Valid @RequestBody ScoreBatchDTO dto) {
        scoreService.saveBatch(dto);
        return R.ok("成绩保存成功", null);
    }

    @PostMapping("/class/{tcId}/submit")
    @PreAuthorize("hasRole('TEACHER')")
    @RepeatSubmit
    @OperLog(module = "成绩管理", operation = "提交成绩审核")
    public R<Integer> submit(@PathVariable Long tcId) {
        int count = scoreService.submitClass(tcId);
        return R.ok("已提交 " + count + " 条成绩记录等待审核", count);
    }

    @GetMapping("/audit/page")
    @PreAuthorize("hasRole('ADMIN')")
    public R<PageResult<ScoreRecord>> auditPage(@RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) Long semesterId,
                                                @RequestParam(required = false) Integer status,
                                                @RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "10") long size) {
        return R.ok(scoreService.auditPage(keyword, semesterId, status, page, size));
    }

    @PostMapping("/{id}/audit")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "成绩管理", operation = "审核成绩")
    public R<Void> audit(@PathVariable Long id, @Valid @RequestBody ScoreAuditDTO dto) {
        scoreService.audit(id, dto);
        return R.ok("审核完成", null);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public R<List<ScoreRecord>> my(@RequestParam(required = false) Long semesterId) {
        return R.ok(scoreService.myScores(semesterId));
    }

    @GetMapping("/export/class/{tcId}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    @OperLog(module = "成绩管理", operation = "导出教学班成绩单")
    public void exportClass(@PathVariable Long tcId, HttpServletResponse response) {
        scoreService.exportClass(tcId, response);
    }

    @GetMapping("/export/my")
    @PreAuthorize("hasRole('STUDENT')")
    @OperLog(module = "成绩管理", operation = "导出个人成绩单")
    public void exportMy(HttpServletResponse response) {
        scoreService.exportMy(response);
    }
}
