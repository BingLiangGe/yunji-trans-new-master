package cn.acheng1314.system.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@ApiModel("菜单返回信息包装")
public class MenuTreeVO implements Serializable {

    @ApiModelProperty(value = "菜单id", example = "100")
    private Integer id;

    @ApiModelProperty(required = true, value = "菜单名称", example = "菜单001")
    private String name;

    @ApiModelProperty(required = true, value = "上级菜单id", example = "0")
    private Integer parentId;

    @ApiModelProperty(required = true, value = "前端显示图标", example = "menu-main")
    private String icon;

    @ApiModelProperty(required = true, value = "前端控制uri", example = "main")
    private String uri;

    @ApiModelProperty(required = true, value = "排序", example = "0")
    private Integer sort;

    @ApiModelProperty(required = true, value = "菜单类型，菜单为0，按钮为1", example = "0")
    private Integer type;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @ApiModelProperty(required = true, value = "下级菜单")
    private List<MenuTreeVO> menus;

    @ApiModelProperty(required = true, value = "下级按钮")
    private List<ButtonTreeVO> buttons;

    @ApiModelProperty(required = true, value = "是否选中")
    private boolean checked;
}
