package com.jxust.grade.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 学生实体类，对应数据表 student
 */
@Data
@TableName("student")
public class Student {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String studentNo;
    private String name;
    private String gender;
    private Long classId;
    private Integer enrollmentYear;
    private String phone;
    private String email;
    private Integer status;
    private Long userId;
    private LocalDateTime createdAt;
    @TableField(exist = false)
    private String className;
    @TableField(exist = false)
    private Long majorId;
    @TableField(exist = false)
    private String majorName;
    @TableField(exist = false)
    private Long collegeId;
    @TableField(exist = false)
    private String collegeName;
}
