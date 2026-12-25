package com.jxust.grade.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 专业实体类，对应数据表 major
 */
@Data
@TableName("major")
public class Major {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String majorCode;
    private String majorName;
    private Long collegeId;
    private String degreeType;
    private Integer duration;
    private LocalDateTime createdAt;
    @TableField(exist = false)
    private String collegeName;
}
