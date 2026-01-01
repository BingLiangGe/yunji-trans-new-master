package cn.acheng1314.system.vo;

import cn.acheng1314.system.entity.SysMenu;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Set;

@Data
@ApiModel("用户和权限包装")
public class UserMenuVO implements Serializable {

    @ApiModelProperty(required = true, value = "用户ID", example = "1")
    private Long userId;

    @ApiModelProperty(required = true, value = "权限uru", example = "/user/me")
    private Set<SysMenu> menus;
}
