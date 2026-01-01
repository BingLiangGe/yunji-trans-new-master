package cn.acheng1314.system.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel("修改角色")
public class UpdateRoleDTO implements Serializable {

    @ApiModelProperty(required = true, value = "角色ID", example = "1")
    @NotNull(message = "角色ID不能为空")
    private Integer id;

    @ApiModelProperty(required = true, value = "角色名称", example = "超级管理员")
    @NotNull(message = "角色名不能为空")
    private String roleName;

    @ApiModelProperty(required = false, value = "角色描述", example = "很厉害的角色")
    private String description;

}
