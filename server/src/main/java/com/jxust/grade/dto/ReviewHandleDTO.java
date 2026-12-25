package com.jxust.grade.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ReviewHandleDTO {

    @NotBlank(message = "请填写答复内容")
    private String reply;
}
