package com.yunji.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class UserHeadImageUpdateDTO {
    @ApiModelProperty(value = "用户头像URL", required = true)
    @NotBlank(message = "头像URL不能为空")
    private String headImage;

}
