package com.jxust.grade.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ChangeApplyDTO {

    @NotNull(message = "成绩记录ID不能为空")
    private Long scoreId;

    @NotNull(message = "平时成绩不能为空")
    @DecimalMin(value = "0", message = "平时成绩不能小于 0")
    @DecimalMax(value = "100", message = "平时成绩不能大于 100")
    private BigDecimal newRegular;

    @NotNull(message = "期中成绩不能为空")
    @DecimalMin(value = "0", message = "期中成绩不能小于 0")
    @DecimalMax(value = "100", message = "期中成绩不能大于 100")
    private BigDecimal newMidterm;

    @NotNull(message = "期末成绩不能为空")
    @DecimalMin(value = "0", message = "期末成绩不能小于 0")
    @DecimalMax(value = "100", message = "期末成绩不能大于 100")
    private BigDecimal newFinal;

    @NotBlank(message = "请填写更正原因")
    private String reason;
}
