package cn.acheng1314.system.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Set;

@Data
@ApiModel("修改角色权限信息包装")
public class UpdateRoleMenuDTO {

    @ApiModelProperty(required = true, value = "角色ID", example = "1")
    @NotNull
    private Integer roleId;

    @ApiModelProperty(required = true, value = "权限ID", example = "[1,2,3]")
    @NotEmpty
    private Set<Integer> menuIds;
}
