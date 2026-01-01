package com.yunji.forms;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

import acheng1314.cn.util.RegexUtils;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class LoginPwdForm {
    @ApiModelProperty(value = "手机", required = true)
//    @Pattern(regexp = RegexUtils.REGEX_MOBILE_EXACT, message = "手机号码格式错误")
    @NotBlank(message = "手机号码不能为空")
    @Size(min = 6, max = 18, message = "手机号长度6~18位")
    private String phone;

    @ApiModelProperty(value = "密码", required = true)
    @Size(min = 6, max = 20, message = "密码长度只能在6-20之间")
    private String passWord;

    private String code;

    private int loginType;
    @ApiModelProperty(value = "设备号", required = true)
    @NotBlank(message = "设备号不能为空")
    private String deviceId;

}
