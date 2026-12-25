package com.jxust.grade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.entity.Teacher;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TeacherMapper extends BaseMapper<Teacher> {

    IPage<Teacher> selectTeacherPage(Page<Teacher> page, @Param("keyword") String keyword,
                                     @Param("collegeId") Long collegeId);

    Teacher selectDetail(@Param("id") Long id);

    Teacher selectByUserId(@Param("userId") Long userId);
}
