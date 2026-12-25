
package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.common.BizException;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.entity.*;
import com.jxust.grade.mapper.*;
import com.jxust.grade.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TeachingClassService {

    private final TeachingClassMapper tcMapper;
    private final CourseMapper courseMapper;
    private final TeacherMapper teacherMapper;
    private final SemesterMapper semesterMapper;
    private final CourseSelectionMapper selectionMapper;
    private final StudentMapper studentMapper;

    public PageResult<TeachingClass> page(String keyword, Long semesterId, Long teacherId, Long courseId,
                                          Integer status, long page, long size) {
        IPage<TeachingClass> result = tcMapper.selectTcPage(new Page<>(page, size),
                StringUtils.hasText(keyword) ? keyword.trim() : null, semesterId, teacherId, courseId, status);
        return PageResult.of(result);
    }

    public PageResult<TeachingClass> availablePage(String keyword, long page, long size) {
        Student student = currentStudent();
        Semester current = semesterMapper.selectOne(new LambdaQueryWrapper<Semester>()
                .eq(Semester::getIsCurrent, 1).last("LIMIT 1"));
        if (current == null) {
            throw new BizException("尚未设置当前学期");
        }
        IPage<TeachingClass> result = tcMapper.selectAvailablePage(new Page<>(page, size), student.getId(),
                current.getId(), StringUtils.hasText(keyword) ? keyword.trim() : null);
        return PageResult.of(result);
    }

    public TeachingClass detail(Long id) {
        TeachingClass tc = tcMapper.selectDetail(id);
        if (tc == null) {
            throw new BizException("教学班不存在");
        }
        return tc;
    }

    public void add(TeachingClass tc) {
        validateTeachingClass(tc);
        Course course = courseMapper.selectById(tc.getCourseId());
        if (course == null) {
            throw new BizException("课程不存在");
        }
        if (teacherMapper.selectById(tc.getTeacherId()) == null) {
            throw new BizException("教师不存在");
        }
        Semester semester = semesterMapper.selectById(tc.getSemesterId());
        if (semester == null) {
            throw new BizException("学期不存在");
        }
        long count = tcMapper.selectCount(new LambdaQueryWrapper<TeachingClass>()
                .eq(TeachingClass::getSemesterId, tc.getSemesterId()));
        tc.setId(null);
        tc.setTcCode(String.format("%s-%s-%02d", semester.getSemesterCode(), course.getCourseNo(), count + 1));
        tc.setSelectedCount(0);
        if (tc.getStatus() == null) {
            tc.setStatus(0);
        }
        if (!StringUtils.hasText(tc.getClassName())) {
            tc.setClassName(course.getCourseName() + "教学班" + String.format("%02d", count + 1));
        }
        tc.setCreatedAt(LocalDateTime.now());
        tcMapper.insert(tc);
    }

    public void update(TeachingClass tc) {
        TeachingClass old = tcMapper.selectById(tc.getId());
        if (old == null) {
            throw new BizException("教学班不存在");
        }
        validateTeachingClass(tc);
        if (tc.getCapacity() != null && tc.getCapacity() < old.getSelectedCount()) {
            throw new BizException("选课容量不能小于当前已选人数（" + old.getSelectedCount() + " 人）");
        }
        tc.setTcCode(null);
        tc.setSelectedCount(null);
        tcMapper.updateById(tc);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        TeachingClass old = tcMapper.selectById(id);
        if (old == null) {
            throw new BizException("教学班不存在");
        }
        long selections = selectionMapper.selectCount(new LambdaQueryWrapper<CourseSelection>()
                .eq(CourseSelection::getTeachingClassId, id));
        if (selections > 0) {
            throw new BizException("该教学班已有选课记录，无法删除");
        }
        tcMapper.deleteById(id);
    }

    public void updateStatus(Long id, Integer status) {
        if (status == null || status < 0 || status > 4) {
            throw new BizException("状态取值不合法");
        }
        TeachingClass old = tcMapper.selectById(id);
        if (old == null) {
            throw new BizException("教学班不存在");
        }
        if (old.getStatus() >= 3 && status < 3) {
            throw new BizException("已结课或已归档的教学班不能回退状态");
        }
        TeachingClass update = new TeachingClass();
        update.setId(id);
        update.setStatus(status);
        tcMapper.updateById(update);
    }

    private void validateTeachingClass(TeachingClass tc) {
        if (tc.getCapacity() == null || tc.getCapacity() <= 0) {
            throw new BizException("选课容量必须大于 0");
        }
        BigDecimal r = nvl(tc.getRegularRatio());
        BigDecimal m = nvl(tc.getMidtermRatio());
        BigDecimal f = nvl(tc.getFinalRatio());
        if (r.compareTo(BigDecimal.ZERO) < 0 || m.compareTo(BigDecimal.ZERO) < 0 || f.compareTo(BigDecimal.ZERO) < 0) {
            throw new BizException("成绩占比不能为负数");
        }
        if (r.add(m).add(f).compareTo(BigDecimal.valueOf(100)) != 0) {
            throw new BizException("平时、期中、期末成绩占比之和必须等于 100%");
        }
        if (!StringUtils.hasText(tc.getPeriod()) || tc.getWeekday() == null) {
            throw new BizException("请填写完整的上课时间");
        }
    }

    private BigDecimal nvl(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private Student currentStudent() {
        Student student = studentMapper.selectByUserId(SecurityUtils.getUserId());
        if (student == null) {
            throw new BizException("当前账号未关联学生信息");
        }
        return student;
    }
}
