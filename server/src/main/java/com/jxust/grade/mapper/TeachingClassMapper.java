package com.jxust.grade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.entity.TeachingClass;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TeachingClassMapper extends BaseMapper<TeachingClass> {

    IPage<TeachingClass> selectTcPage(Page<TeachingClass> page, @Param("keyword") String keyword,
                                      @Param("semesterId") Long semesterId, @Param("teacherId") Long teacherId,
                                      @Param("courseId") Long courseId, @Param("status") Integer status);

    IPage<TeachingClass> selectAvailablePage(Page<TeachingClass> page, @Param("studentId") Long studentId,
                                             @Param("semesterId") Long semesterId, @Param("keyword") String keyword);

    TeachingClass selectDetail(@Param("id") Long id);

    List<TeachingClass> selectByTeacher(@Param("teacherId") Long teacherId, @Param("semesterId") Long semesterId);

    int incrementSelected(@Param("id") Long id);

    int decrementSelected(@Param("id") Long id);

    int countWeekdayConflict(@Param("studentId") Long studentId, @Param("semesterId") Long semesterId,
                             @Param("weekday") Integer weekday, @Param("period") String period);

    int countCourseSelected(@Param("studentId") Long studentId, @Param("semesterId") Long semesterId,
                            @Param("courseId") Long courseId);
}
