package cn.acheng1314.system.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

@Data
@ApiModel("角色ID信息包装")
@NoArgsConstructor
@AllArgsConstructor
public class RoleIdDTO {

    @ApiModelProperty(required = true, value = "角色ID", example = "1")
    @NotNull(message = "角色ID不能为空")
    private Integer roleId;

}
