package com.jxust.grade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jxust.grade.entity.CourseSelection;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CourseSelectionMapper extends BaseMapper<CourseSelection> {

    List<CourseSelection> selectMySelections(@Param("studentId") Long studentId,
                                             @Param("semesterId") Long semesterId, @Param("keyword") String keyword);

    CourseSelection selectByTcAndStudent(@Param("tcId") Long tcId, @Param("studentId") Long studentId);

    CourseSelection selectDetail(@Param("id") Long id);

    List<CourseSelection> selectActiveByTc(@Param("tcId") Long tcId);
}
