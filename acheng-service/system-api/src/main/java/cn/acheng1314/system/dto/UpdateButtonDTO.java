package cn.acheng1314.system.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel("修改按钮")
public class UpdateButtonDTO implements Serializable {

    @ApiModelProperty(required = true, value = "按钮Id", example = "10")
    @NotNull(message = "更新按钮必须有id")
    private Integer id;

    @ApiModelProperty(required = true, value = "菜单名称", example = "菜单名称")
    @NotNull(message = "按钮名称不能为空！")
    private String name;

    @ApiModelProperty(required = true, value = "按钮访问地址，前端映射", example = "按钮uri")
    @NotNull(message = "按钮映射地址不能为空！")
    private String uri;

    @NotNull(message = "按钮图标不能为空！")
    @ApiModelProperty(required = true, value = "按钮图标", example = "btn-blue")
    private String icon;

    @NotNull(message = "上级菜单不能为空！")
    @ApiModelProperty(required = true, value = "父菜单id", example = "1")
    private Integer parentId;

    @NotNull(message = "权限标识不能为空！")
    @ApiModelProperty(required = true, value = "权限标识", example = "1")
    private String permission;

}
