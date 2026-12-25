package com.jxust.grade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.entity.ScoreRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ScoreRecordMapper extends BaseMapper<ScoreRecord> {

    List<ScoreRecord> selectByClass(@Param("tcId") Long tcId);

    ScoreRecord selectDetail(@Param("id") Long id);

    ScoreRecord selectByTcAndStudent(@Param("tcId") Long tcId, @Param("studentId") Long studentId);

    IPage<ScoreRecord> selectAuditPage(Page<ScoreRecord> page, @Param("keyword") String keyword,
                                       @Param("semesterId") Long semesterId, @Param("status") Integer status);

    List<ScoreRecord> selectApprovedList(@Param("semesterId") Long semesterId, @Param("collegeId") Long collegeId,
                                         @Param("courseId") Long courseId, @Param("tcId") Long tcId,
                                         @Param("studentId") Long studentId, @Param("teacherId") Long teacherId);

    List<ScoreRecord> selectStudentScores(@Param("studentId") Long studentId, @Param("semesterId") Long semesterId);
}
