package cn.acheng1314.system.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel("角色勾选状态")
public class RoleCheckedVO implements Serializable {

    @ApiModelProperty(required = true, value = "角色ID", example = "1")
    private Integer id;

    @ApiModelProperty(required = true, value = "是否选中", example = "true")
    private Boolean checked;

}
