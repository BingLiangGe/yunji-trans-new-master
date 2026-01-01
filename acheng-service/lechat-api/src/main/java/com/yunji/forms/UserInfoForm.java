package com.yunji.forms;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class UserInfoForm {

    private String token;
    private String phone;
    private String code;
    private String password;
    @ApiModelProperty(value = "昵称", required = true)
    @NotBlank(message = "昵称不能为空")
    private String nick;
    private String name;

}
