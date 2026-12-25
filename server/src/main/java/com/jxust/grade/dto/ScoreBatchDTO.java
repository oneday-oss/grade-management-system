package com.jxust.grade.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class ScoreBatchDTO {

    @NotNull(message = "教学班ID不能为空")
    private Long teachingClassId;

    @Valid
    @NotEmpty(message = "成绩列表不能为空")
    private List<ScoreItem> items;
}
