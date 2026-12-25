package com.jxust.grade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.entity.Clazz;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ClazzMapper extends BaseMapper<Clazz> {

    IPage<Clazz> selectClassPage(Page<Clazz> page, @Param("keyword") String keyword,
                                 @Param("majorId") Long majorId, @Param("collegeId") Long collegeId);

    List<Clazz> selectClassList(@Param("majorId") Long majorId, @Param("collegeId") Long collegeId);
}
