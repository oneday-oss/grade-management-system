
package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.common.BizException;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.ScoreCalculator;
import com.jxust.grade.dto.ChangeApplyDTO;
import com.jxust.grade.dto.ReviewApplyDTO;
import com.jxust.grade.dto.ReviewHandleDTO;
import com.jxust.grade.dto.ScoreAuditDTO;
import com.jxust.grade.entity.*;
import com.jxust.grade.mapper.*;
import com.jxust.grade.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ApplyService {

    private final ScoreChangeApplyMapper changeMapper;
    private final ScoreReviewMapper reviewMapper;
    private final ScoreRecordMapper scoreMapper;
    private final TeachingClassMapper tcMapper;
    private final TeacherMapper teacherMapper;
    private final StudentMapper studentMapper;
    private final ScoreService scoreService;

    // ---------------- 成绩更正申请（教师发起，管理员审核） ----------------

    public PageResult<ScoreChangeApply> changePage(Integer status, String keyword, long page, long size) {
        Long teacherId = null;
        if ("TEACHER".equals(SecurityUtils.getRole())) {
            teacherId = currentTeacher().getId();
        }
        IPage<ScoreChangeApply> result = changeMapper.selectApplyPage(new Page<>(page, size), status, teacherId,
                StringUtils.hasText(keyword) ? keyword.trim() : null);
        return PageResult.of(result);
    }

    @Transactional(rollbackFor = Exception.class)
    public void applyChange(ChangeApplyDTO dto) {
        Teacher teacher = currentTeacher();
        ScoreRecord score = scoreMapper.selectDetail(dto.getScoreId());
        if (score == null) {
            throw new BizException("成绩记录不存在");
        }
        if (!teacher.getId().equals(score.getTeacherId())) {
            throw new BizException(403, "只能为本人在教学班的成绩申请更正");
        }
        if (score.getStatus() == null || score.getStatus() != 2) {
            throw new BizException("只有已通过审核的成绩才能申请更正");
        }
        long pending = changeMapper.selectCount(new LambdaQueryWrapper<ScoreChangeApply>()
                .eq(ScoreChangeApply::getScoreId, score.getId()).eq(ScoreChangeApply::getStatus, 0));
        if (pending > 0) {
            throw new BizException("该成绩已有待审核的更正申请，请勿重复提交");
        }
        BigDecimal newTotal = ScoreCalculator.calcTotal(dto.getNewRegular(), dto.getNewMidterm(), dto.getNewFinal(),
                score.getRegularRatio(), score.getMidtermRatio(), score.getFinalRatio());
        ScoreChangeApply apply = new ScoreChangeApply();
        apply.setScoreId(score.getId());
        apply.setTeachingClassId(score.getTeachingClassId());
        apply.setStudentId(score.getStudentId());
        apply.setTeacherId(teacher.getId());
        apply.setOldTotal(score.getTotalScore());
        apply.setNewRegular(dto.getNewRegular());
        apply.setNewMidterm(dto.getNewMidterm());
        apply.setNewFinal(dto.getNewFinal());
        apply.setNewTotal(newTotal);
        apply.setReason(dto.getReason());
        apply.setStatus(0);
        apply.setCreatedAt(LocalDateTime.now());
        changeMapper.insert(apply);
    }

    @Transactional(rollbackFor = Exception.class)
    public void auditChange(Long id, ScoreAuditDTO dto) {
        ScoreChangeApply apply = changeMapper.selectById(id);
        if (apply == null) {
            throw new BizException("更正申请不存在");
        }
        if (apply.getStatus() == null || apply.getStatus() != 0) {
            throw new BizException("该申请已处理，不能重复审核");
        }
        boolean approved = Boolean.TRUE.equals(dto.getApproved());
        if (!approved && !StringUtils.hasText(dto.getComment())) {
            throw new BizException("驳回申请时必须填写审核意见");
        }
        if (approved) {
            ScoreRecord score = scoreMapper.selectById(apply.getScoreId());
            if (score == null) {
                throw new BizException("成绩记录不存在");
            }
            score.setRegularScore(apply.getNewRegular());
            score.setMidtermScore(apply.getNewMidterm());
            score.setFinalScore(apply.getNewFinal());
            score.setTotalScore(apply.getNewTotal());
            score.setGradeLevel(ScoreCalculator.levelOf(apply.getNewTotal()));
            score.setGradePoint(ScoreCalculator.pointOf(apply.getNewTotal()));
            score.setUpdatedAt(LocalDateTime.now());
            scoreMapper.updateById(score);
        }
        changeMapper.update(null, new LambdaUpdateWrapper<ScoreChangeApply>()
                .eq(ScoreChangeApply::getId, id)
                .set(ScoreChangeApply::getStatus, approved ? 1 : 2)
                .set(ScoreChangeApply::getAuditBy, SecurityUtils.getUserId())
                .set(ScoreChangeApply::getAuditTime, LocalDateTime.now())
                .set(ScoreChangeApply::getAuditComment, dto.getComment()));
        scoreService.evictStatsCache();
    }

    public void cancelChange(Long id) {
        ScoreChangeApply apply = changeMapper.selectById(id);
        if (apply == null) {
            throw new BizException("更正申请不存在");
        }
        Teacher teacher = currentTeacher();
        if (!teacher.getId().equals(apply.getTeacherId())) {
            throw new BizException(403, "只能撤销本人提交的申请");
        }
        if (apply.getStatus() == null || apply.getStatus() != 0) {
            throw new BizException("只有待审核的申请可以撤销");
        }
        ScoreChangeApply update = new ScoreChangeApply();
        update.setId(id);
        update.setStatus(3);
        changeMapper.updateById(update);
    }

    // ---------------- 成绩复核申请（学生发起，教师处理） ----------------

    public PageResult<ScoreReview> reviewPage(Integer status, String keyword, long page, long size) {
        String role = SecurityUtils.getRole();
        Long teacherId = null;
        Long studentId = null;
        if ("TEACHER".equals(role)) {
            teacherId = currentTeacher().getId();
        } else if ("STUDENT".equals(role)) {
            studentId = currentStudent().getId();
        }
        IPage<ScoreReview> result = reviewMapper.selectReviewPage(new Page<>(page, size), status, teacherId, studentId,
                StringUtils.hasText(keyword) ? keyword.trim() : null);
        return PageResult.of(result);
    }

    @Transactional(rollbackFor = Exception.class)
    public void applyReview(ReviewApplyDTO dto) {
        Student student = currentStudent();
        ScoreRecord score = scoreMapper.selectDetail(dto.getScoreId());
        if (score == null || !student.getId().equals(score.getStudentId())) {
            throw new BizException("成绩记录不存在");
        }
        if (score.getStatus() == null || score.getStatus() != 2) {
            throw new BizException("只有已发布的成绩才能申请复核");
        }
        long pending = reviewMapper.selectCount(new LambdaQueryWrapper<ScoreReview>()
                .eq(ScoreReview::getScoreId, score.getId()).eq(ScoreReview::getStatus, 0));
        if (pending > 0) {
            throw new BizException("该成绩已有一条待处理的复核申请，请耐心等待");
        }
        ScoreReview review = new ScoreReview();
        review.setScoreId(score.getId());
        review.setStudentId(student.getId());
        review.setTeachingClassId(score.getTeachingClassId());
        review.setReason(dto.getReason());
        review.setStatus(0);
        review.setCreatedAt(LocalDateTime.now());
        reviewMapper.insert(review);
    }

    @Transactional(rollbackFor = Exception.class)
    public void handleReview(Long id, ReviewHandleDTO dto) {
        ScoreReview review = reviewMapper.selectDetail(id);
        if (review == null) {
            throw new BizException("复核申请不存在");
        }
        if (review.getStatus() == null || review.getStatus() != 0) {
            throw new BizException("该复核申请已处理");
        }
        if ("TEACHER".equals(SecurityUtils.getRole())) {
            Teacher teacher = currentTeacher();
            TeachingClass tc = tcMapper.selectById(review.getTeachingClassId());
            if (tc == null || !teacher.getId().equals(tc.getTeacherId())) {
                throw new BizException(403, "只能处理本人任教课程的成绩复核");
            }
        }
        reviewMapper.update(null, new LambdaUpdateWrapper<ScoreReview>()
                .eq(ScoreReview::getId, id)
                .set(ScoreReview::getStatus, 1)
                .set(ScoreReview::getReply, dto.getReply())
                .set(ScoreReview::getHandlerId, SecurityUtils.getUserId())
                .set(ScoreReview::getHandleTime, LocalDateTime.now()));
    }

    private Teacher currentTeacher() {
        Teacher teacher = teacherMapper.selectByUserId(SecurityUtils.getUserId());
        if (teacher == null) {
            throw new BizException("当前账号未关联教师信息");
        }
        return teacher;
    }

    private Student currentStudent() {
        Student student = studentMapper.selectByUserId(SecurityUtils.getUserId());
        if (student == null) {
            throw new BizException("当前账号未关联学生信息");
        }
        return student;
    }
}
