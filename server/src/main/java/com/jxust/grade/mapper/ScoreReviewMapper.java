package com.jxust.grade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.entity.ScoreReview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ScoreReviewMapper extends BaseMapper<ScoreReview> {

    IPage<ScoreReview> selectReviewPage(Page<ScoreReview> page, @Param("status") Integer status,
                                        @Param("teacherId") Long teacherId, @Param("studentId") Long studentId,
                                        @Param("keyword") String keyword);

    ScoreReview selectDetail(@Param("id") Long id);
}
