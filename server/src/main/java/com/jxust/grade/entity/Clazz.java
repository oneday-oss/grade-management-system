package com.jxust.grade.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 班级实体类，对应数据表 clazz
 */
@Data
@TableName("clazz")
public class Clazz {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String classNo;
    private String className;
    private Long majorId;
    private Integer gradeYear;
    private String counselor;
    private LocalDateTime createdAt;
    @TableField(exist = false)
    private String majorName;
    @TableField(exist = false)
    private Long collegeId;
    @TableField(exist = false)
    private String collegeName;
}
