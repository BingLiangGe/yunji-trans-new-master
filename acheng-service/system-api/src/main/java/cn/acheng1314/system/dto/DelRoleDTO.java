package cn.acheng1314.system.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@ApiModel("修改角色")
public class DelRoleDTO implements Serializable {

    @ApiModelProperty(required = true, value = "角色ID", example = "1")
    @NotEmpty(message = "角色ID不能为空")
    private List<Integer> ids;
}
