package com.jxust.grade.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ScoreAuditDTO {

    @NotNull(message = "审核结果不能为空")
    private Boolean approved;

    private String comment;
}
