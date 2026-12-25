package com.jxust.grade.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 成绩复核申请实体类，对应数据表 score_review
 */
@Data
@TableName("score_review")
public class ScoreReview {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long scoreId;
    private Long studentId;
    private Long teachingClassId;
    private String reason;
    private Integer status;
    private String reply;
    private Long handlerId;
    private LocalDateTime handleTime;
    private LocalDateTime createdAt;
    @TableField(exist = false)
    private String studentNo;
    @TableField(exist = false)
    private String studentName;
    @TableField(exist = false)
    private String courseName;
    @TableField(exist = false)
    private String tcName;
    @TableField(exist = false)
    private String teacherName;
    @TableField(exist = false)
    private BigDecimal totalScore;
    @TableField(exist = false)
    private String className;
}
