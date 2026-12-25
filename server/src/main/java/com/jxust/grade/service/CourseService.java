
package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.common.BizException;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.entity.Course;
import com.jxust.grade.entity.TeachingClass;
import com.jxust.grade.mapper.CourseMapper;
import com.jxust.grade.mapper.TeachingClassMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseMapper courseMapper;
    private final TeachingClassMapper teachingClassMapper;

    public PageResult<Course> page(String keyword, Long collegeId, String courseType, long page, long size) {
        IPage<Course> result = courseMapper.selectCoursePage(new Page<>(page, size),
                StringUtils.hasText(keyword) ? keyword.trim() : null, collegeId,
                StringUtils.hasText(courseType) ? courseType : null);
        return PageResult.of(result);
    }

    public List<Course> options() {
        return courseMapper.selectOptions();
    }

    public void add(Course course) {
        if (courseMapper.selectCount(new LambdaQueryWrapper<Course>()
                .eq(Course::getCourseNo, course.getCourseNo())) > 0) {
            throw new BizException("课程编号已存在");
        }
        course.setId(null);
        course.setCreatedAt(LocalDateTime.now());
        courseMapper.insert(course);
    }

    public void update(Course course) {
        if (courseMapper.selectById(course.getId()) == null) {
            throw new BizException("课程不存在");
        }
        LambdaQueryWrapper<Course> qw = new LambdaQueryWrapper<Course>()
                .eq(Course::getCourseNo, course.getCourseNo()).ne(Course::getId, course.getId());
        if (courseMapper.selectCount(qw) > 0) {
            throw new BizException("课程编号已存在");
        }
        courseMapper.updateById(course);
    }

    public void delete(Long id) {
        if (teachingClassMapper.selectCount(new LambdaQueryWrapper<TeachingClass>()
                .eq(TeachingClass::getCourseId, id)) > 0) {
            throw new BizException("该课程已开设教学班，无法删除");
        }
        courseMapper.deleteById(id);
    }
}
