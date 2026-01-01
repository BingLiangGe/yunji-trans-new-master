package cn.acheng1314.system.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@ApiModel("修改用户角色")
public class UpdateUserRoleDTO implements Serializable {

    @ApiModelProperty(required = true, value = "用户ID", example = "1")
    @NotNull(message = "用户ID不能为空!")
    private Long userId;

    @ApiModelProperty(required = true, value = "用户ID", example = "1")
    @NotEmpty(message = "勾选列表不能为空!")
    private List<RoleCheckedVO> roleCheckedList;

}
