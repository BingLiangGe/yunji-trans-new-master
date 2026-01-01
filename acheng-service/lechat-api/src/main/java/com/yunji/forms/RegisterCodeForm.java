package com.yunji.forms;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import acheng1314.cn.util.RegexUtils;
import org.springframework.web.context.annotation.ApplicationScope;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class RegisterCodeForm {
    @ApiModelProperty(value = "手机号", required = true)
//    @Pattern(regexp = RegexUtils.REGEX_MOBILE_EXACT, message = "手机号码格式错误")
    @NotBlank(message = "手机号码不能为空")
    @Size(min = 6, max = 18, message = "手机号长度6~18位")
    private String phone;

    @ApiModelProperty(value = "验证码", required = true)
    @Size(min = 4, max = 6, message = "验证码只能在4-6之间")
    private String code;

    @ApiModelProperty(value = "密码", required = true)
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度只能在6-20之间")
    private String passWord;

    @ApiModelProperty(value = "设备号", required = true)
    @NotBlank(message = "设备号不能为空")
    private String deviceId;

    @ApiModelProperty(value = "国家代码", required = true)
    @NotBlank(message = "国家代码不能为空")
    private String countryCode;

    @ApiModelProperty(value = "国家", required = true)
    @NotBlank(message = "国家名称不能为空")
    private String countryName;

    private int loginType;

}
