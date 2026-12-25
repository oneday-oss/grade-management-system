package com.jxust.grade.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReviewApplyDTO {

    @NotNull(message = "成绩记录ID不能为空")
    private Long scoreId;

    @NotBlank(message = "请填写复核理由")
    private String reason;
}
