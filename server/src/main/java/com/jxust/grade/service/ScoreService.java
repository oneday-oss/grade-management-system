
package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jxust.grade.common.BizException;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.common.ScoreCalculator;
import com.jxust.grade.dto.ScoreAuditDTO;
import com.jxust.grade.dto.ScoreBatchDTO;
import com.jxust.grade.dto.ScoreItem;
import com.jxust.grade.entity.*;
import com.jxust.grade.mapper.*;
import com.jxust.grade.security.SecurityUtils;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ScoreService {

    private final ScoreRecordMapper scoreMapper;
    private final TeachingClassMapper tcMapper;
    private final CourseSelectionMapper selectionMapper;
    private final TeacherMapper teacherMapper;
    private final StudentMapper studentMapper;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    /**
     * 查询教学班成绩册；若存在已选课但尚未生成成绩记录的学生，自动补建草稿记录
     */
    @Transactional(rollbackFor = Exception.class)
    public List<ScoreRecord> classScores(Long tcId) {
        checkOwnership(tcId);
        List<CourseSelection> actives = selectionMapper.selectActiveByTc(tcId);
        List<ScoreRecord> existing = scoreMapper.selectByClass(tcId);
        Set<Long> selectionIds = existing.stream().map(ScoreRecord::getSelectionId).collect(Collectors.toSet());
        for (CourseSelection selection : actives) {
            if (!selectionIds.contains(selection.getId())) {
                ScoreRecord record = new ScoreRecord();
                record.setSelectionId(selection.getId());
                record.setTeachingClassId(tcId);
                record.setStudentId(selection.getStudentId());
                record.setStatus(0);
                record.setUpdatedAt(LocalDateTime.now());
                scoreMapper.insert(record);
            }
        }
        return scoreMapper.selectByClass(tcId);
    }

    /**
     * 批量保存成绩草稿，按占比重新计算总评、等级与绩点
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveBatch(ScoreBatchDTO dto) {
        TeachingClass tc = checkOwnership(dto.getTeachingClassId());
        if (tc.getStatus() == null || tc.getStatus() != 3) {
            throw new BizException("教学班尚未结课，不能录入成绩");
        }
        for (ScoreItem item : dto.getItems()) {
            ScoreRecord record = scoreMapper.selectByTcAndStudent(tc.getId(), item.getStudentId());
            if (record == null) {
                throw new BizException("学生不在该教学班选课名单中");
            }
            if (record.getStatus() != null && (record.getStatus() == 1 || record.getStatus() == 2)) {
                throw new BizException("学生 " + record.getStudentName() + " 的成绩已提交或已通过审核，不能修改");
            }
            if (item.getRegularScore() == null || item.getFinalScore() == null) {
                throw new BizException("平时成绩与期末成绩不能为空");
            }
            boolean needMidterm = tc.getMidtermRatio() != null && tc.getMidtermRatio().compareTo(BigDecimal.ZERO) > 0;
            if (needMidterm && item.getMidtermScore() == null) {
                throw new BizException("期中成绩不能为空");
            }
            BigDecimal total = ScoreCalculator.calcTotal(item.getRegularScore(), item.getMidtermScore(),
                    item.getFinalScore(), tc.getRegularRatio(), tc.getMidtermRatio(), tc.getFinalRatio());
            record.setRegularScore(item.getRegularScore());
            record.setMidtermScore(item.getMidtermScore());
            record.setFinalScore(item.getFinalScore());
            record.setTotalScore(total);
            record.setGradeLevel(ScoreCalculator.levelOf(total));
            record.setGradePoint(ScoreCalculator.pointOf(total));
            record.setStatus(0);
            record.setUpdatedAt(LocalDateTime.now());
            scoreMapper.updateById(record);
        }
    }

    /**
     * 提交整个教学班的成绩：要求全部学生成绩完整，状态变为待审核
     */
    @Transactional(rollbackFor = Exception.class)
    public int submitClass(Long tcId) {
        checkOwnership(tcId);
        TeachingClass tc = tcMapper.selectById(tcId);
        if (tc == null || tc.getStatus() == null || tc.getStatus() != 3) {
            throw new BizException("教学班尚未结课，不能提交成绩");
        }
        List<ScoreRecord> list = scoreMapper.selectByClass(tcId);
        if (list.isEmpty()) {
            throw new BizException("该教学班暂无成绩记录");
        }
        long incomplete = list.stream().filter(r -> r.getTotalScore() == null).count();
        if (incomplete > 0) {
            throw new BizException("还有 " + incomplete + " 名学生未录入完整成绩，无法提交审核");
        }
        long locked = list.stream().filter(r -> r.getStatus() != null && (r.getStatus() == 1 || r.getStatus() == 2)).count();
        if (locked > 0) {
            throw new BizException("该教学班成绩已提交或已通过审核，请勿重复提交");
        }
        LocalDateTime now = LocalDateTime.now();
        for (ScoreRecord record : list) {
            scoreMapper.update(null, new LambdaUpdateWrapper<ScoreRecord>()
                    .eq(ScoreRecord::getId, record.getId())
                    .set(ScoreRecord::getStatus, 1)
                    .set(ScoreRecord::getSubmitTime, now)
                    .set(ScoreRecord::getAuditBy, null)
                    .set(ScoreRecord::getAuditTime, null)
                    .set(ScoreRecord::getAuditComment, null));
        }
        return list.size();
    }

    public PageResult<ScoreRecord> auditPage(String keyword, Long semesterId, Integer status, long page, long size) {
        return PageResult.of(scoreMapper.selectAuditPage(
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size),
                StringUtils.hasText(keyword) ? keyword.trim() : null, semesterId, status));
    }

    /**
     * 管理员审核：通过后成绩生效并锁定，退回后教师可修改并重新提交
     */
    @Transactional(rollbackFor = Exception.class)
    public void audit(Long id, ScoreAuditDTO dto) {
        ScoreRecord record = scoreMapper.selectById(id);
        if (record == null) {
            throw new BizException("成绩记录不存在");
        }
        if (record.getStatus() == null || record.getStatus() != 1) {
            throw new BizException("该成绩记录当前不是待审核状态");
        }
        boolean approved = Boolean.TRUE.equals(dto.getApproved());
        if (!approved && !StringUtils.hasText(dto.getComment())) {
            throw new BizException("退回成绩时必须填写审核意见");
        }
        scoreMapper.update(null, new LambdaUpdateWrapper<ScoreRecord>()
                .eq(ScoreRecord::getId, id)
                .set(ScoreRecord::getStatus, approved ? 2 : 3)
                .set(ScoreRecord::getAuditBy, SecurityUtils.getUserId())
                .set(ScoreRecord::getAuditTime, LocalDateTime.now())
                .set(ScoreRecord::getAuditComment, dto.getComment()));
        evictStatsCache();
    }

    public List<ScoreRecord> myScores(Long semesterId) {
        Student student = currentStudent();
        return scoreMapper.selectStudentScores(student.getId(), semesterId);
    }

    public void exportClass(Long tcId, HttpServletResponse response) {
        TeachingClass tc = checkOwnership(tcId);
        List<ScoreRecord> list = scoreMapper.selectByClass(tcId);
        String[] headers = {"序号", "学号", "姓名", "行政班级", "平时成绩", "期中成绩", "期末成绩", "总评成绩", "成绩等级", "绩点", "状态"};
        List<String[]> rows = new ArrayList<>();
        int index = 1;
        for (ScoreRecord r : list) {
            rows.add(new String[]{String.valueOf(index++), r.getStudentNo(), r.getStudentName(), r.getClassName(),
                    num(r.getRegularScore()), num(r.getMidtermScore()), num(r.getFinalScore()), num(r.getTotalScore()),
                    r.getGradeLevel() == null ? "" : r.getGradeLevel(), num(r.getGradePoint()),
                    ScoreCalculator.statusName(r.getStatus())});
        }
        exportWorkbook(response, tc.getCourseName() + "-" + tc.getClassName() + "成绩单.xlsx", "成绩单", headers, rows);
    }

    public void exportMy(HttpServletResponse response) {
        Student student = currentStudent();
        List<ScoreRecord> list = scoreMapper.selectStudentScores(student.getId(), null);
        String[] headers = {"学期", "课程编号", "课程名称", "学分", "平时成绩", "期中成绩", "期末成绩", "总评成绩", "成绩等级", "绩点", "授课教师"};
        List<String[]> rows = new ArrayList<>();
        for (ScoreRecord r : list) {
            rows.add(new String[]{r.getSemesterName(), r.getCourseNo(), r.getCourseName(), num(r.getCredit()),
                    num(r.getRegularScore()), num(r.getMidtermScore()), num(r.getFinalScore()), num(r.getTotalScore()),
                    r.getGradeLevel(), num(r.getGradePoint()), r.getTeacherName()});
        }
        exportWorkbook(response, "成绩单-" + student.getStudentNo() + "-" + student.getName() + ".xlsx", "成绩单", headers, rows);
    }

    private TeachingClass checkOwnership(Long tcId) {
        TeachingClass tc = tcMapper.selectDetail(tcId);
        if (tc == null) {
            throw new BizException("教学班不存在");
        }
        if ("TEACHER".equals(SecurityUtils.getRole())) {
            Teacher teacher = teacherMapper.selectByUserId(SecurityUtils.getUserId());
            if (teacher == null || !tc.getTeacherId().equals(teacher.getId())) {
                throw new BizException(403, "只能操作本人任教的教学班");
            }
        }
        return tc;
    }

    private Student currentStudent() {
        Student student = studentMapper.selectByUserId(SecurityUtils.getUserId());
        if (student == null) {
            throw new BizException("当前账号未关联学生信息");
        }
        return student;
    }

    private void exportWorkbook(HttpServletResponse response, String fileName, String sheetName,
                                String[] headers, List<String[]> rows) {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet(sheetName);
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 16 * 256);
            }
            for (int r = 0; r < rows.size(); r++) {
                Row row = sheet.createRow(r + 1);
                String[] data = rows.get(r);
                for (int c = 0; c < data.length; c++) {
                    row.createCell(c).setCellValue(data[c] == null ? "" : data[c]);
                }
            }
            workbook.write(out);
            String encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20");
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encoded);
            response.getOutputStream().write(out.toByteArray());
            response.getOutputStream().flush();
        } catch (Exception e) {
            throw new BizException("导出失败：" + e.getMessage());
        }
    }

    private String num(BigDecimal value) {
        return value == null ? "" : value.stripTrailingZeros().toPlainString();
    }

    public void evictStatsCache() {
        try {
            Set<String> keys = redisTemplate.keys("stats:*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
        } catch (Exception ignored) {
            // 缓存清理失败不影响主流程
        }
    }
}
