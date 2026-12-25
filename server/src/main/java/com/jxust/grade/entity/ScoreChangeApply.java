package com.jxust.grade.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 成绩更正申请实体类，对应数据表 score_change_apply
 */
@Data
@TableName("score_change_apply")
public class ScoreChangeApply {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long scoreId;
    private Long teachingClassId;
    private Long studentId;
    private Long teacherId;
    private BigDecimal oldTotal;
    private BigDecimal newRegular;
    private BigDecimal newMidterm;
    private BigDecimal newFinal;
    private BigDecimal newTotal;
    private String reason;
    private Integer status;
    private Long auditBy;
    private LocalDateTime auditTime;
    private String auditComment;
    private LocalDateTime createdAt;
    @TableField(exist = false)
    private String studentNo;
    @TableField(exist = false)
    private String studentName;
    @TableField(exist = false)
    private String className;
    @TableField(exist = false)
    private String courseName;
    @TableField(exist = false)
    private String tcName;
    @TableField(exist = false)
    private String teacherName;
    @TableField(exist = false)
    private String auditName;
}
