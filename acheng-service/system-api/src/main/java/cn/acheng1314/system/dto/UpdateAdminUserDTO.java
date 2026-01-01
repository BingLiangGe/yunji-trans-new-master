package cn.acheng1314.system.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@ApiModel(value = "系统用户信息包装")
@Data
public class UpdateAdminUserDTO implements Serializable {

    @ApiModelProperty(required = true, value = "昵称", example = "管理员001")
    @NotNull(message = "用户ID不能为空")
    private Long id;

    @ApiModelProperty(required = true, value = "昵称", example = "管理员001")
    @NotNull(message = "昵称不能为空")
    private String nickname;

    @ApiModelProperty(required = true, value = "登录用户名", example = "pc859107393")
    @NotNull(message = "用户名不能为空")
    private String username;

    @ApiModelProperty(required = true, value = "登录密码，小写16位MD5", example = "********")
    private String password;

    @ApiModelProperty(required = true, value = "性别", example = "1")
    @NotNull(message = "性别不能为空")
    private Integer sex;

    @ApiModelProperty(required = true, value = "电话", example = "18654666585")
    @NotNull(message = "电话不能为空")
    private String mobile;

    @ApiModelProperty(required = true, value = "部门", example = "技术部")
    @NotNull(message = "部门不能为空")
    private String department;

    @ApiModelProperty(required = true, value = "职位", example = "JAVA工程师")
    @NotNull(message = "职位不能为空")
    private String jobTitle;

    @ApiModelProperty(required = true, value = "邮箱", example = "123123123@qq.com")
    @Email(message = "邮箱不能为空")
    private String email;

    @ApiModelProperty(required = true, value = "用户状态", example = "true")
    @NotNull(message = "用户状态不能为空")
    private Boolean enabled;


}
