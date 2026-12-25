package com.jxust.grade.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 教学班实体类，对应数据表 teaching_class
 */
@Data
@TableName("teaching_class")
public class TeachingClass {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String tcCode;
    private Long courseId;
    private Long teacherId;
    private Long semesterId;
    private String className;
    private Integer capacity;
    private Integer selectedCount;
    private Integer weekday;
    private String period;
    private String classroom;
    private BigDecimal regularRatio;
    private BigDecimal midtermRatio;
    private BigDecimal finalRatio;
    private Integer status;
    private LocalDateTime createdAt;
    @TableField(exist = false)
    private String courseNo;
    @TableField(exist = false)
    private String courseName;
    @TableField(exist = false)
    private String courseType;
    @TableField(exist = false)
    private BigDecimal credit;
    @TableField(exist = false)
    private String teacherName;
    @TableField(exist = false)
    private String semesterCode;
    @TableField(exist = false)
    private String semesterName;
    @TableField(exist = false)
    private String collegeName;
    @TableField(exist = false)
    private Boolean selected;
}
