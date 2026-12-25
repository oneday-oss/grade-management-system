package com.jxust.grade.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CaptchaVO {

    private String uuid;
    private String image;
}
