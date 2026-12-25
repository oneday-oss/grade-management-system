
package com.jxust.grade.controller;

import com.jxust.grade.annotation.OperLog;
import com.jxust.grade.annotation.RepeatSubmit;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.R;
import com.jxust.grade.dto.ChangeApplyDTO;
import com.jxust.grade.dto.ReviewApplyDTO;
import com.jxust.grade.dto.ReviewHandleDTO;
import com.jxust.grade.dto.ScoreAuditDTO;
import com.jxust.grade.entity.ScoreChangeApply;
import com.jxust.grade.entity.ScoreReview;
import com.jxust.grade.service.ApplyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/applies")
@RequiredArgsConstructor
public class ApplyController {

    private final ApplyService applyService;

    @GetMapping("/change/page")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public R<PageResult<ScoreChangeApply>> changePage(@RequestParam(required = false) Integer status,
                                                       @RequestParam(required = false) String keyword,
                                                       @RequestParam(defaultValue = "1") long page,
                                                       @RequestParam(defaultValue = "10") long size) {
        return R.ok(applyService.changePage(status, keyword, page, size));
    }

    @PostMapping("/change")
    @PreAuthorize("hasRole('TEACHER')")
    @RepeatSubmit
    @OperLog(module = "成绩管理", operation = "申请更正成绩")
    public R<Void> applyChange(@Valid @RequestBody ChangeApplyDTO dto) {
        applyService.applyChange(dto);
        return R.ok("更正申请已提交，等待管理员审核", null);
    }

    @PostMapping("/change/{id}/audit")
    @PreAuthorize("hasRole('ADMIN')")
    @OperLog(module = "成绩管理", operation = "审核成绩更正申请")
    public R<Void> auditChange(@PathVariable Long id, @Valid @RequestBody ScoreAuditDTO dto) {
        applyService.auditChange(id, dto);
        return R.ok("审核完成", null);
    }

    @PutMapping("/change/{id}/cancel")
    @PreAuthorize("hasRole('TEACHER')")
    @OperLog(module = "成绩管理", operation = "撤销成绩更正申请")
    public R<Void> cancelChange(@PathVariable Long id) {
        applyService.cancelChange(id);
        return R.ok();
    }

    @GetMapping("/review/page")
    public R<PageResult<ScoreReview>> reviewPage(@RequestParam(required = false) Integer status,
                                                 @RequestParam(required = false) String keyword,
                                                 @RequestParam(defaultValue = "1") long page,
                                                 @RequestParam(defaultValue = "10") long size) {
        return R.ok(applyService.reviewPage(status, keyword, page, size));
    }

    @PostMapping("/review")
    @PreAuthorize("hasRole('STUDENT')")
    @RepeatSubmit
    @OperLog(module = "成绩管理", operation = "申请成绩复核")
    public R<Void> applyReview(@Valid @RequestBody ReviewApplyDTO dto) {
        applyService.applyReview(dto);
        return R.ok("复核申请已提交", null);
    }

    @PostMapping("/review/{id}/handle")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    @OperLog(module = "成绩管理", operation = "处理成绩复核申请")
    public R<Void> handleReview(@PathVariable Long id, @Valid @RequestBody ReviewHandleDTO dto) {
        applyService.handleReview(id, dto);
        return R.ok("处理完成", null);
    }
}
