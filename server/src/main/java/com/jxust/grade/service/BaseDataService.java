
package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.common.BizException;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.entity.*;
import com.jxust.grade.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BaseDataService {

    private final CollegeMapper collegeMapper;
    private final MajorMapper majorMapper;
    private final ClazzMapper clazzMapper;
    private final SemesterMapper semesterMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    private final CourseMapper courseMapper;
    private final TeachingClassMapper teachingClassMapper;

    // ---------------- 学院 ----------------
    public List<College> listColleges() {
        return collegeMapper.selectList(new LambdaQueryWrapper<College>().orderByAsc(College::getId));
    }

    public void saveCollege(College college) {
        if (existsCollegeCode(college)) {
            throw new BizException("学院编码已存在");
        }
        college.setId(null);
        college.setCreatedAt(LocalDateTime.now());
        collegeMapper.insert(college);
    }

    public void updateCollege(College college) {
        College old = collegeMapper.selectById(college.getId());
        if (old == null) {
            throw new BizException("学院不存在");
        }
        if (existsCollegeCode(college)) {
            throw new BizException("学院编码已存在");
        }
        collegeMapper.updateById(college);
    }

    public void deleteCollege(Long id) {
        if (majorMapper.selectCount(new LambdaQueryWrapper<Major>().eq(Major::getCollegeId, id)) > 0) {
            throw new BizException("该学院下存在专业，无法删除");
        }
        if (teacherMapper.selectCount(new LambdaQueryWrapper<Teacher>().eq(Teacher::getCollegeId, id)) > 0) {
            throw new BizException("该学院下存在教师，无法删除");
        }
        if (courseMapper.selectCount(new LambdaQueryWrapper<Course>().eq(Course::getCollegeId, id)) > 0) {
            throw new BizException("该学院下存在课程，无法删除");
        }
        collegeMapper.deleteById(id);
    }

    private boolean existsCollegeCode(College college) {
        LambdaQueryWrapper<College> qw = new LambdaQueryWrapper<College>()
                .eq(College::getCollegeCode, college.getCollegeCode());
        if (college.getId() != null) {
            qw.ne(College::getId, college.getId());
        }
        return collegeMapper.selectCount(qw) > 0;
    }

    // ---------------- 专业 ----------------
    public List<Major> listMajors(Long collegeId) {
        LambdaQueryWrapper<Major> qw = new LambdaQueryWrapper<Major>().orderByAsc(Major::getId);
        if (collegeId != null) {
            qw.eq(Major::getCollegeId, collegeId);
        }
        List<Major> list = majorMapper.selectList(qw);
        Map<Long, String> collegeMap = listColleges().stream()
                .collect(Collectors.toMap(College::getId, College::getCollegeName));
        list.forEach(m -> m.setCollegeName(collegeMap.get(m.getCollegeId())));
        return list;
    }

    public void saveMajor(Major major) {
        if (majorMapper.selectCount(new LambdaQueryWrapper<Major>().eq(Major::getMajorCode, major.getMajorCode())) > 0) {
            throw new BizException("专业代码已存在");
        }
        major.setId(null);
        major.setCreatedAt(LocalDateTime.now());
        majorMapper.insert(major);
    }

    public void updateMajor(Major major) {
        if (majorMapper.selectById(major.getId()) == null) {
            throw new BizException("专业不存在");
        }
        LambdaQueryWrapper<Major> qw = new LambdaQueryWrapper<Major>()
                .eq(Major::getMajorCode, major.getMajorCode()).ne(Major::getId, major.getId());
        if (majorMapper.selectCount(qw) > 0) {
            throw new BizException("专业代码已存在");
        }
        majorMapper.updateById(major);
    }

    public void deleteMajor(Long id) {
        if (clazzMapper.selectCount(new LambdaQueryWrapper<Clazz>().eq(Clazz::getMajorId, id)) > 0) {
            throw new BizException("该专业下存在班级，无法删除");
        }
        majorMapper.deleteById(id);
    }

    // ---------------- 班级 ----------------
    public PageResult<Clazz> classPage(String keyword, Long majorId, Long collegeId, long page, long size) {
        IPage<Clazz> result = clazzMapper.selectClassPage(new Page<>(page, size),
                trim(keyword), majorId, collegeId);
        return PageResult.of(result);
    }

    public List<Clazz> classList(Long majorId, Long collegeId) {
        return clazzMapper.selectClassList(majorId, collegeId);
    }

    public void saveClazz(Clazz clazz) {
        if (clazzMapper.selectCount(new LambdaQueryWrapper<Clazz>().eq(Clazz::getClassNo, clazz.getClassNo())) > 0) {
            throw new BizException("班级编号已存在");
        }
        clazz.setId(null);
        clazz.setCreatedAt(LocalDateTime.now());
        clazzMapper.insert(clazz);
    }

    public void updateClazz(Clazz clazz) {
        if (clazzMapper.selectById(clazz.getId()) == null) {
            throw new BizException("班级不存在");
        }
        LambdaQueryWrapper<Clazz> qw = new LambdaQueryWrapper<Clazz>()
                .eq(Clazz::getClassNo, clazz.getClassNo()).ne(Clazz::getId, clazz.getId());
        if (clazzMapper.selectCount(qw) > 0) {
            throw new BizException("班级编号已存在");
        }
        clazzMapper.updateById(clazz);
    }

    public void deleteClazz(Long id) {
        if (studentMapper.selectCount(new LambdaQueryWrapper<Student>().eq(Student::getClassId, id)) > 0) {
            throw new BizException("该班级下存在学生，无法删除");
        }
        clazzMapper.deleteById(id);
    }

    // ---------------- 学期 ----------------
    public List<Semester> listSemesters() {
        return semesterMapper.selectList(new LambdaQueryWrapper<Semester>().orderByDesc(Semester::getId));
    }

    public void saveSemester(Semester semester) {
        if (semesterMapper.selectCount(new LambdaQueryWrapper<Semester>()
                .eq(Semester::getSemesterCode, semester.getSemesterCode())) > 0) {
            throw new BizException("学期编码已存在");
        }
        semester.setId(null);
        semester.setCreatedAt(LocalDateTime.now());
        if (semester.getIsCurrent() == null) {
            semester.setIsCurrent(0);
        }
        if (semester.getStatus() == null) {
            semester.setStatus(1);
        }
        semesterMapper.insert(semester);
    }

    public void updateSemester(Semester semester) {
        if (semesterMapper.selectById(semester.getId()) == null) {
            throw new BizException("学期不存在");
        }
        LambdaQueryWrapper<Semester> qw = new LambdaQueryWrapper<Semester>()
                .eq(Semester::getSemesterCode, semester.getSemesterCode()).ne(Semester::getId, semester.getId());
        if (semesterMapper.selectCount(qw) > 0) {
            throw new BizException("学期编码已存在");
        }
        semesterMapper.updateById(semester);
    }

    public void deleteSemester(Long id) {
        if (teachingClassMapper.selectCount(new LambdaQueryWrapper<TeachingClass>()
                .eq(TeachingClass::getSemesterId, id)) > 0) {
            throw new BizException("该学期下存在教学班，无法删除");
        }
        semesterMapper.deleteById(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void setCurrentSemester(Long id) {
        if (semesterMapper.selectById(id) == null) {
            throw new BizException("学期不存在");
        }
        semesterMapper.update(null, new LambdaUpdateWrapper<Semester>().set(Semester::getIsCurrent, 0));
        semesterMapper.update(null, new LambdaUpdateWrapper<Semester>()
                .eq(Semester::getId, id).set(Semester::getIsCurrent, 1));
    }

    public Semester currentSemester() {
        return semesterMapper.selectOne(new LambdaQueryWrapper<Semester>()
                .eq(Semester::getIsCurrent, 1).last("LIMIT 1"));
    }

    private String trim(String text) {
        return StringUtils.hasText(text) ? text.trim() : null;
    }
}
