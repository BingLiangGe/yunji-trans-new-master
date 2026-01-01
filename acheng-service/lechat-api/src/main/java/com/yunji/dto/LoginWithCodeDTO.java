package com.yunji.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Data
public class LoginWithCodeDTO {
    @ApiModelProperty(value = "手机", required = true)
//    @Pattern(regexp = RegexUtils.REGEX_MOBILE_EXACT, message = "手机号码格式错误")
    @NotBlank(message = "手机号码不能为空")
    @Size(min = 6, max = 18, message = "手机号长度6~18位")
    private String phone;

    @ApiModelProperty(value = "验证码", required = true)
    @NotBlank(message = "验证码不能为空")
    private String code;

    @ApiModelProperty(value = "设备号", required = true)
    @NotBlank(message = "设备号不能为空")
    private String deviceId;

}
