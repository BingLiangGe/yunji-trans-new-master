package cn.acheng1314.admin.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.admin.annotation.RefreshAuthority;
import cn.acheng1314.admin.security.entity.JwtUser;
import cn.acheng1314.system.dto.*;
import cn.acheng1314.system.feign.SysMenuService;
import cn.acheng1314.system.vo.MenuTreeVO;
import cn.acheng1314.system.vo.MenuVo;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/menu")
@AllArgsConstructor
@ApiOperation("后台菜单相关接口")
public class SysMenuController {

    private final SysMenuService sysMenuService;

    @PostMapping("/getMenuByAdmin")
    @ApiOperation(value = "获取管理员菜单")
    public ResponseWrap<MenuVo> getMenuByAdmin(@AuthenticationPrincipal JwtUser jwtUser) {
        return sysMenuService.getMenuByAdmin(new AdminIdDTO(jwtUser.getId()));
    }

    /**
     * 添加菜单
     *
     * @param dto
     * @return
     */
    @PostMapping("/addMenu")
    @ApiOperation(value = "添加菜单")
    public ResponseWrap<Boolean> addMenu(@Validated @RequestBody AddMenuDTO dto) {
        return sysMenuService.addMenu(dto);
    }

    /**
     * 添加页面按钮
     *
     * @param dto
     * @return
     */
    @PostMapping("/addButton")
    @ApiOperation(value = "添加按钮")
    public ResponseWrap<Boolean> addButton(@Validated @RequestBody AddButtonDTO dto) {
        return sysMenuService.addButton(dto);
    }

    @PostMapping("/updateMenu")
    @ApiOperation(value = "更新菜单")
    @RefreshAuthority
    public ResponseWrap<Boolean> updateMenu(@Validated @RequestBody UpdateMenuDTO dto) {
        return sysMenuService.updateMenu(dto);
    }

    @PostMapping("/updateButton")
    @ApiOperation(value = "更新按钮")
    @RefreshAuthority
    public ResponseWrap<Boolean> updateButton(@Validated @RequestBody UpdateButtonDTO dto) {
        return sysMenuService.updateButton(dto);
    }

    @PostMapping("/delMenuOrButton")
    @ApiOperation(value = "删除菜单或按钮")
    @RefreshAuthority
    public ResponseWrap<Boolean> delMenuOrButton(@Validated @RequestBody DelMenuOrButtonDTO dto) {
        return sysMenuService.delMenuOrButton(dto);
    }

    @PostMapping("/menuTree")
    @ApiOperation(value = "角色权限树")
    public ResponseWrap<MenuTreeVO> menuTree(@Validated @RequestBody RoleIdDTO dto) {
        return sysMenuService.menuTree(dto);
    }

    @PostMapping("/updateRoleMenu")
    @ApiOperation("修改角色权限")
    @RefreshAuthority
    public ResponseWrap<Boolean> updateRoleMenu(@Validated @RequestBody UpdateRoleMenuDTO dto) {
        return sysMenuService.updateRoleMenu(dto);
    }


    @PostMapping("/allMenu")
    @ApiOperation("全部菜单")
    public ResponseWrap<MenuVo> allMenu() {
        return sysMenuService.allMenu();
    }

}
