package com.jxust.grade.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ScoreItem {

    @NotNull(message = "学生ID不能为空")
    private Long studentId;

    @DecimalMin(value = "0", message = "平时成绩不能小于 0")
    @DecimalMax(value = "100", message = "平时成绩不能大于 100")
    private BigDecimal regularScore;

    @DecimalMin(value = "0", message = "期中成绩不能小于 0")
    @DecimalMax(value = "100", message = "期中成绩不能大于 100")
    private BigDecimal midtermScore;

    @DecimalMin(value = "0", message = "期末成绩不能小于 0")
    @DecimalMax(value = "100", message = "期末成绩不能大于 100")
    private BigDecimal finalScore;
}
