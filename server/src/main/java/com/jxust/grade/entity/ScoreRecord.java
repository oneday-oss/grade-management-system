package com.jxust.grade.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 成绩记录实体类，对应数据表 score_record
 */
@Data
@TableName("score_record")
public class ScoreRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long selectionId;
    private Long teachingClassId;
    private Long studentId;
    private BigDecimal regularScore;
    private BigDecimal midtermScore;
    private BigDecimal finalScore;
    private BigDecimal totalScore;
    private String gradeLevel;
    private BigDecimal gradePoint;
    private Integer status;
    private LocalDateTime submitTime;
    private Long auditBy;
    private LocalDateTime auditTime;
    private String auditComment;
    private LocalDateTime updatedAt;
    @TableField(exist = false)
    private String studentNo;
    @TableField(exist = false)
    private String studentName;
    @TableField(exist = false)
    private String className;
    @TableField(exist = false)
    private String majorName;
    @TableField(exist = false)
    private String courseNo;
    @TableField(exist = false)
    private String courseName;
    @TableField(exist = false)
    private BigDecimal credit;
    @TableField(exist = false)
    private String courseType;
    @TableField(exist = false)
    private String teacherName;
    @TableField(exist = false)
    private Long semesterId;
    @TableField(exist = false)
    private String semesterCode;
    @TableField(exist = false)
    private String semesterName;
    @TableField(exist = false)
    private String tcName;
    @TableField(exist = false)
    private BigDecimal regularRatio;
    @TableField(exist = false)
    private BigDecimal midtermRatio;
    @TableField(exist = false)
    private BigDecimal finalRatio;
    @TableField(exist = false)
    private Long teacherId;
}
