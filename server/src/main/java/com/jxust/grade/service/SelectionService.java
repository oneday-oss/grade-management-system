
package com.jxust.grade.service;

import com.jxust.grade.common.BizException;
import com.jxust.grade.entity.CourseSelection;
import com.jxust.grade.entity.ScoreRecord;
import com.jxust.grade.entity.Student;
import com.jxust.grade.entity.TeachingClass;
import com.jxust.grade.mapper.CourseSelectionMapper;
import com.jxust.grade.mapper.ScoreRecordMapper;
import com.jxust.grade.mapper.StudentMapper;
import com.jxust.grade.mapper.TeachingClassMapper;
import com.jxust.grade.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SelectionService {

    private final CourseSelectionMapper selectionMapper;
    private final TeachingClassMapper tcMapper;
    private final StudentMapper studentMapper;
    private final ScoreRecordMapper scoreMapper;

    public List<CourseSelection> mySelections(Long semesterId, String keyword) {
        Student student = currentStudent();
        return selectionMapper.selectMySelections(student.getId(), semesterId,
                StringUtils.hasText(keyword) ? keyword.trim() : null);
    }

    /**
     * 学生选课：校验选课状态、重复选课、时间冲突与容量，采用条件更新防止超卖
     */
    @Transactional(rollbackFor = Exception.class)
    public void select(Long teachingClassId) {
        Student student = currentStudent();
        TeachingClass tc = tcMapper.selectDetail(teachingClassId);
        if (tc == null) {
            throw new BizException("教学班不存在");
        }
        if (tc.getStatus() == null || tc.getStatus() != 1) {
            throw new BizException("该教学班当前不在选课时间内");
        }
        CourseSelection exist = selectionMapper.selectByTcAndStudent(teachingClassId, student.getId());
        if (exist != null && exist.getStatus() != null && exist.getStatus() == 1) {
            throw new BizException("您已选过该教学班，请勿重复选课");
        }
        if (tcMapper.countCourseSelected(student.getId(), tc.getSemesterId(), tc.getCourseId()) > 0) {
            throw new BizException("本学期已选过该课程，不能重复选课");
        }
        if (tcMapper.countWeekdayConflict(student.getId(), tc.getSemesterId(), tc.getWeekday(), tc.getPeriod()) > 0) {
            throw new BizException("该教学班上课时间与已选课程冲突");
        }
        int updated = tcMapper.incrementSelected(teachingClassId);
        if (updated == 0) {
            throw new BizException("该教学班选课人数已满");
        }
        if (exist != null) {
            CourseSelection update = new CourseSelection();
            update.setId(exist.getId());
            update.setStatus(1);
            update.setSelectTime(LocalDateTime.now());
            selectionMapper.updateById(update);
        } else {
            CourseSelection selection = new CourseSelection();
            selection.setTeachingClassId(teachingClassId);
            selection.setStudentId(student.getId());
            selection.setSelectTime(LocalDateTime.now());
            selection.setStatus(1);
            selectionMapper.insert(selection);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void drop(Long selectionId) {
        Student student = currentStudent();
        CourseSelection selection = selectionMapper.selectDetail(selectionId);
        if (selection == null || !student.getId().equals(selection.getStudentId())) {
            throw new BizException("选课记录不存在");
        }
        if (selection.getStatus() == null || selection.getStatus() != 1) {
            throw new BizException("该课程已退选");
        }
        TeachingClass tc = tcMapper.selectById(selection.getTeachingClassId());
        if (tc == null || tc.getStatus() == null || tc.getStatus() != 1) {
            throw new BizException("选课已截止，不能退选");
        }
        ScoreRecord score = scoreMapper.selectByTcAndStudent(tc.getId(), student.getId());
        if (score != null && ((score.getStatus() != null && score.getStatus() != 0) || score.getTotalScore() != null)) {
            throw new BizException("该课程已录入成绩，不能退选");
        }
        CourseSelection update = new CourseSelection();
        update.setId(selection.getId());
        update.setStatus(0);
        selectionMapper.updateById(update);
        tcMapper.decrementSelected(tc.getId());
    }

    private Student currentStudent() {
        Student student = studentMapper.selectByUserId(SecurityUtils.getUserId());
        if (student == null) {
            throw new BizException("当前账号未关联学生信息");
        }
        return student;
    }
}
