
package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jxust.grade.common.BizException;
import com.jxust.grade.entity.*;
import com.jxust.grade.mapper.*;
import com.jxust.grade.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatsService {

    private static final String[] LEVELS = {"优秀", "良好", "中等", "及格", "不及格"};

    private final CollegeMapper collegeMapper;
    private final MajorMapper majorMapper;
    private final ClazzMapper clazzMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final CourseMapper courseMapper;
    private final SemesterMapper semesterMapper;
    private final TeachingClassMapper tcMapper;
    private final CourseSelectionMapper selectionMapper;
    private final ScoreRecordMapper scoreMapper;
    private final ScoreChangeApplyMapper changeMapper;
    private final ScoreReviewMapper reviewMapper;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    /**
     * 管理员首页概览：基础数据规模、待办数量与总体成绩分布
     */
    public Map<String, Object> overview() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("collegeCount", collegeMapper.selectCount(null));
        data.put("majorCount", majorMapper.selectCount(null));
        data.put("classCount", clazzMapper.selectCount(null));
        data.put("studentCount", studentMapper.selectCount(null));
        data.put("teacherCount", teacherMapper.selectCount(null));
        data.put("courseCount", courseMapper.selectCount(null));
        data.put("teachingClassCount", tcMapper.selectCount(null));
        data.put("selectionCount", selectionMapper.selectCount(new LambdaQueryWrapper<CourseSelection>()
                .eq(CourseSelection::getStatus, 1)));

        Semester current = semesterMapper.selectOne(new LambdaQueryWrapper<Semester>()
                .eq(Semester::getIsCurrent, 1).last("LIMIT 1"));
        if (current != null) {
            data.put("currentSemesterId", current.getId());
            data.put("currentSemesterCode", current.getSemesterCode());
            data.put("currentSemesterName", current.getSemesterName());
        }
        data.put("pendingAuditCount", scoreMapper.selectCount(new LambdaQueryWrapper<ScoreRecord>()
                .eq(ScoreRecord::getStatus, 1)));
        data.put("pendingChangeCount", changeMapper.selectCount(new LambdaQueryWrapper<ScoreChangeApply>()
                .eq(ScoreChangeApply::getStatus, 0)));
        data.put("pendingReviewCount", reviewMapper.selectCount(new LambdaQueryWrapper<ScoreReview>()
                .eq(ScoreReview::getStatus, 0)));

        List<ScoreRecord> approved = scoreMapper.selectApprovedList(null, null, null, null, null, null);
        Map<String, Object> summary = summarize(approved);
        data.put("scoreCount", approved.size());
        data.put("avgScore", summary.get("avgScore"));
        data.put("passRate", summary.get("passRate"));
        data.put("gpaAvg", summary.get("gpaAvg"));
        data.put("distribution", summary.get("distribution"));

        // 课程平均分 TOP5
        Map<String, List<ScoreRecord>> byCourse = approved.stream()
                .collect(Collectors.groupingBy(ScoreRecord::getCourseName, LinkedHashMap::new, Collectors.toList()));
        List<Map<String, Object>> topCourses = new ArrayList<>();
        byCourse.forEach((courseName, list) -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("courseName", courseName);
            item.put("count", list.size());
            item.put("avgScore", round(avg(list)));
            topCourses.add(item);
        });
        topCourses.sort((a, b) -> Double.compare((Double) b.get("avgScore"), (Double) a.get("avgScore")));
        data.put("topCourses", topCourses.stream().limit(5).toList());
        return data;
    }

    /**
     * 教学班成绩统计：平均分、最高/最低分、及格率、优秀率、五档分布与平均绩点（Redis 缓存 5 分钟）
     */
    public Map<String, Object> courseStats(Long tcId) {
        return cached("stats:course:" + tcId, () -> {
            TeachingClass tc = tcMapper.selectDetail(tcId);
            if (tc == null) {
                throw new BizException("教学班不存在");
            }
            List<ScoreRecord> list = scoreMapper.selectApprovedList(null, null, null, tcId, null, null);
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("tcId", tcId);
            data.put("courseName", tc.getCourseName());
            data.put("tcName", tc.getClassName());
            data.put("teacherName", tc.getTeacherName());
            data.put("semesterName", tc.getSemesterName());
            data.put("enrolled", selectionMapper.selectActiveByTc(tcId).size());
            data.put("approvedCount", list.size());
            data.putAll(summarize(list));
            return data;
        });
    }

    public List<Map<String, Object>> courseRanking(Long tcId) {
        List<ScoreRecord> list = scoreMapper.selectApprovedList(null, null, null, tcId, null, null);
        List<Map<String, Object>> ranking = new ArrayList<>();
        BigDecimal lastScore = null;
        int rank = 0;
        for (int i = 0; i < list.size(); i++) {
            ScoreRecord r = list.get(i);
            if (lastScore == null || r.getTotalScore().compareTo(lastScore) != 0) {
                rank = i + 1;
                lastScore = r.getTotalScore();
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("rank", rank);
            item.put("studentNo", r.getStudentNo());
            item.put("studentName", r.getStudentName());
            item.put("className", r.getClassName());
            item.put("regularScore", r.getRegularScore());
            item.put("midtermScore", r.getMidtermScore());
            item.put("finalScore", r.getFinalScore());
            item.put("totalScore", r.getTotalScore());
            item.put("gradeLevel", r.getGradeLevel());
            item.put("gradePoint", r.getGradePoint());
            ranking.add(item);
        }
        return ranking;
    }

    /**
     * 总体成绩统计：可按学期、学院、课程筛选
     */
    public Map<String, Object> overallStats(Long semesterId, Long collegeId, Long courseId) {
        String key = "stats:overall:" + semesterId + ":" + collegeId + ":" + courseId;
        return cached(key, () -> {
            List<ScoreRecord> list = scoreMapper.selectApprovedList(semesterId, collegeId, courseId, null, null, null);
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("total", list.size());
            data.putAll(summarize(list));
            Map<String, List<ScoreRecord>> byCourse = list.stream()
                    .collect(Collectors.groupingBy(ScoreRecord::getCourseName, LinkedHashMap::new, Collectors.toList()));
            List<Map<String, Object>> courses = new ArrayList<>();
            byCourse.forEach((name, items) -> {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("courseName", name);
                item.put("count", items.size());
                item.put("avgScore", round(avg(items)));
                item.put("maxScore", max(items));
                item.put("minScore", min(items));
                item.put("passRate", passRate(items));
                courses.add(item);
            });
            courses.sort((a, b) -> Double.compare((Double) b.get("avgScore"), (Double) a.get("avgScore")));
            data.put("courses", courses);
            return data;
        });
    }

    /**
     * 教师工作台：本人各教学班的平均分与及格率
     */
    public Map<String, Object> teacherOverview() {
        Teacher teacher = currentTeacher();
        List<TeachingClass> classes = tcMapper.selectByTeacher(teacher.getId(), null);
        List<ScoreRecord> approved = scoreMapper.selectApprovedList(null, null, null, null, null, teacher.getId());
        Map<Long, List<ScoreRecord>> byTc = approved.stream().collect(Collectors.groupingBy(ScoreRecord::getTeachingClassId));
        List<Map<String, Object>> classStats = new ArrayList<>();
        int totalSelected = 0;
        for (TeachingClass tc : classes) {
            totalSelected += tc.getSelectedCount() == null ? 0 : tc.getSelectedCount();
            List<ScoreRecord> items = byTc.getOrDefault(tc.getId(), Collections.emptyList());
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("tcId", tc.getId());
            item.put("courseName", tc.getCourseName());
            item.put("tcName", tc.getClassName());
            item.put("semesterName", tc.getSemesterName());
            item.put("status", tc.getStatus());
            item.put("selectedCount", tc.getSelectedCount());
            item.put("approvedCount", items.size());
            item.put("avgScore", round(avg(items)));
            item.put("passRate", passRate(items));
            classStats.add(item);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("teachingClassCount", classes.size());
        data.put("studentCount", totalSelected);
        data.put("avgScore", round(avg(approved)));
        data.put("passRate", passRate(approved));
        data.put("classes", classStats);
        return data;
    }

    /**
     * 学生学业概览：平均分、加权绩点、已获学分、挂科数
     */
    public Map<String, Object> studentOverview() {
        Student student = currentStudent();
        List<ScoreRecord> list = scoreMapper.selectStudentScores(student.getId(), null);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("courseCount", list.size());
        data.put("avgScore", round(avg(list)));
        data.put("failCount", list.stream().filter(r -> r.getTotalScore() != null
                && r.getTotalScore().compareTo(BigDecimal.valueOf(60)) < 0).count());
        data.put("excellentCount", list.stream().filter(r -> r.getTotalScore() != null
                && r.getTotalScore().compareTo(BigDecimal.valueOf(90)) >= 0).count());

        BigDecimal totalCredit = BigDecimal.ZERO;
        BigDecimal earnedCredit = BigDecimal.ZERO;
        BigDecimal scoreTimesCredit = BigDecimal.ZERO;
        BigDecimal pointTimesCredit = BigDecimal.ZERO;
        for (ScoreRecord r : list) {
            BigDecimal credit = r.getCredit() == null ? BigDecimal.ZERO : r.getCredit();
            totalCredit = totalCredit.add(credit);
            if (r.getTotalScore() != null) {
                scoreTimesCredit = scoreTimesCredit.add(r.getTotalScore().multiply(credit));
                pointTimesCredit = pointTimesCredit.add((r.getGradePoint() == null ? BigDecimal.ZERO : r.getGradePoint()).multiply(credit));
                if (r.getTotalScore().compareTo(BigDecimal.valueOf(60)) >= 0) {
                    earnedCredit = earnedCredit.add(credit);
                }
            }
        }
        data.put("totalCredits", totalCredit.stripTrailingZeros().toPlainString());
        data.put("earnedCredits", earnedCredit.stripTrailingZeros().toPlainString());
        if (totalCredit.compareTo(BigDecimal.ZERO) > 0) {
            data.put("weightedAvg", scoreTimesCredit.divide(totalCredit, 2, RoundingMode.HALF_UP).doubleValue());
            data.put("gpa", pointTimesCredit.divide(totalCredit, 2, RoundingMode.HALF_UP).doubleValue());
        } else {
            data.put("weightedAvg", 0.0);
            data.put("gpa", 0.0);
        }
        return data;
    }

    public List<ScoreRecord> transcript() {
        Student student = currentStudent();
        return scoreMapper.selectStudentScores(student.getId(), null);
    }

    // ---------------- 内部工具方法 ----------------

    private Map<String, Object> summarize(List<ScoreRecord> list) {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("avgScore", round(avg(list)));
        summary.put("maxScore", max(list));
        summary.put("minScore", min(list));
        summary.put("passRate", passRate(list));
        summary.put("gpaAvg", round(gpaAvg(list)));
        long excellent = list.stream().filter(r -> r.getTotalScore() != null
                && r.getTotalScore().compareTo(BigDecimal.valueOf(90)) >= 0).count();
        summary.put("excellentRate", list.isEmpty() ? 0.0 : round(excellent * 100.0 / list.size()));
        summary.put("distribution", distribution(list));
        return summary;
    }

    private List<Map<String, Object>> distribution(List<ScoreRecord> list) {
        Map<String, Long> counts = list.stream().filter(r -> r.getGradeLevel() != null)
                .collect(Collectors.groupingBy(ScoreRecord::getGradeLevel, Collectors.counting()));
        List<Map<String, Object>> result = new ArrayList<>();
        for (String level : LEVELS) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", level);
            item.put("count", counts.getOrDefault(level, 0L));
            result.add(item);
        }
        return result;
    }

    private double avg(List<ScoreRecord> list) {
        return list.stream().filter(r -> r.getTotalScore() != null)
                .mapToDouble(r -> r.getTotalScore().doubleValue()).average().orElse(0);
    }

    private double gpaAvg(List<ScoreRecord> list) {
        return list.stream().filter(r -> r.getGradePoint() != null)
                .mapToDouble(r -> r.getGradePoint().doubleValue()).average().orElse(0);
    }

    private double max(List<ScoreRecord> list) {
        return list.stream().filter(r -> r.getTotalScore() != null)
                .mapToDouble(r -> r.getTotalScore().doubleValue()).max().orElse(0);
    }

    private double min(List<ScoreRecord> list) {
        return list.stream().filter(r -> r.getTotalScore() != null)
                .mapToDouble(r -> r.getTotalScore().doubleValue()).min().orElse(0);
    }

    private double passRate(List<ScoreRecord> list) {
        if (list.isEmpty()) {
            return 0;
        }
        long pass = list.stream().filter(r -> r.getTotalScore() != null
                && r.getTotalScore().compareTo(BigDecimal.valueOf(60)) >= 0).count();
        return round(pass * 100.0 / list.size());
    }

    private double round(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private Map<String, Object> cached(String key, Supplier<Map<String, Object>> supplier) {
        try {
            String json = redisTemplate.opsForValue().get(key);
            if (json != null) {
                return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {
                });
            }
        } catch (Exception ignored) {
            // 缓存读取异常时回源数据库
        }
        Map<String, Object> value = supplier.get();
        try {
            redisTemplate.opsForValue().set(key, objectMapper.writeValueAsString(value), 5, TimeUnit.MINUTES);
        } catch (Exception ignored) {
            // 缓存写入失败不影响结果
        }
        return value;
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
