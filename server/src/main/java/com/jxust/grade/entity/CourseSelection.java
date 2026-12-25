package com.jxust.grade.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 选课记录实体类，对应数据表 course_selection
 */
@Data
@TableName("course_selection")
public class CourseSelection {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long teachingClassId;
    private Long studentId;
    private LocalDateTime selectTime;
    private Integer status;
    @TableField(exist = false)
    private String studentNo;
    @TableField(exist = false)
    private String studentName;
    @TableField(exist = false)
    private String className;
    @TableField(exist = false)
    private String tcName;
    @TableField(exist = false)
    private String tcCode;
    @TableField(exist = false)
    private String courseNo;
    @TableField(exist = false)
    private String courseName;
    @TableField(exist = false)
    private BigDecimal credit;
    @TableField(exist = false)
    private String teacherName;
    @TableField(exist = false)
    private Long semesterId;
    @TableField(exist = false)
    private String semesterCode;
    @TableField(exist = false)
    private String semesterName;
    @TableField(exist = false)
    private Integer weekday;
    @TableField(exist = false)
    private String period;
    @TableField(exist = false)
    private String classroom;
    @TableField(exist = false)
    private String courseType;
    @TableField(exist = false)
    private Integer scoreStatus;
    @TableField(exist = false)
    private BigDecimal totalScore;
}
