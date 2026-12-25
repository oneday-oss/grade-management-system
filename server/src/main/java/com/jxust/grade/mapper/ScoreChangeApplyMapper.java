package com.jxust.grade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.entity.ScoreChangeApply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ScoreChangeApplyMapper extends BaseMapper<ScoreChangeApply> {

    IPage<ScoreChangeApply> selectApplyPage(Page<ScoreChangeApply> page, @Param("status") Integer status,
                                            @Param("teacherId") Long teacherId, @Param("keyword") String keyword);

    ScoreChangeApply selectDetail(@Param("id") Long id);
}
