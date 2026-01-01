package cn.acheng1314.system.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel("修改菜单")
public class UpdateMenuDTO implements Serializable {

    @ApiModelProperty(required = true, value = "菜单Id", example = "10")
    @NotNull(message = "更新菜单必须有id")
    private Integer id;

    @ApiModelProperty(required = true, value = "菜单名称", example = "菜单名称")
    @NotNull(message = "菜单名称不能为空！")
    private String name;

    @ApiModelProperty(required = true, value = "菜单访问地址，前端映射", example = "菜单uri")
    @NotNull(message = "菜单访问地址不能为空！")
    private String uri;

    @ApiModelProperty(required = true, value = "菜单图标", example = "btn-blue")
    @NotNull(message = "菜单图标不能为空！")
    private String icon;

    @ApiModelProperty(required = true, value = "排序", example = "10")
    private Integer sort;

    @ApiModelProperty(required = true, value = "父菜单id", example = "1")
    @NotNull(message = "上级菜单不能为空！")
    private Integer parentId;


}
