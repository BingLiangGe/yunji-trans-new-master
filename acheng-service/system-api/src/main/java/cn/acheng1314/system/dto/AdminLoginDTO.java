package cn.acheng1314.system.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;


@ApiModel(value = "系统用户登陆信息包装")
@Data
public class AdminLoginDTO implements Serializable {
    @ApiModelProperty(required = true, value = "登录用户名", example = "9999")
    private String userLogin;

    @ApiModelProperty(required = true, value = "登录密码，使用小写32位md5加密后的结果", example = "****")
    private String userPass;
}
