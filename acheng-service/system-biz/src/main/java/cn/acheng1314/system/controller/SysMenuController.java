package cn.acheng1314.system.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.system.dto.*;
import cn.acheng1314.system.service.IMenuService;
import cn.acheng1314.system.vo.MenuTreeVO;
import cn.acheng1314.system.vo.MenuVo;
import cn.acheng1314.system.vo.UserMenuVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/menu")
@ApiOperation("后台菜单相关接口")
public class SysMenuController {

    @Autowired
    private IMenuService menuService;

    @PostMapping("/getMenuByAdmin")
    @ApiOperation(value = "获取管理员菜单")
    public ResponseWrap<MenuVo> getMenuByAdmin(@Validated @RequestBody AdminIdDTO dto) {
        return ResponseWrap.<MenuVo>instance().wrap(menuService.getMenu(dto.getAdminId()), "获取数据成功！");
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
        return ResponseWrap.<Boolean>instance().wrap(menuService.addMenu(dto), "添加菜单成功！");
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
        return ResponseWrap.<Boolean>instance().wrap(menuService.addButton(dto), "添加按钮成功！");
    }

    @PostMapping("/updateMenu")
    @ApiOperation(value = "更新菜单")
    public ResponseWrap<Boolean> updateMenu(@Validated @RequestBody UpdateMenuDTO dto) {
        return ResponseWrap.<Boolean>instance().wrap(menuService.updateMenu(dto), "更新菜单成功！");
    }

    @PostMapping("/updateButton")
    @ApiOperation(value = "更新按钮")
    public ResponseWrap<Boolean> updateButton(@Validated @RequestBody UpdateButtonDTO dto) {
        return ResponseWrap.<Boolean>instance().wrap(menuService.updateButton(dto), "更新按钮成功！");
    }

    @PostMapping("/delMenuOrButton")
    @ApiOperation(value = "删除菜单或按钮")
    public ResponseWrap<Boolean> delMenuOrButton(@Validated @RequestBody DelMenuOrButtonDTO dto) {
        return ResponseWrap.<Boolean>instance().wrap(menuService.delMenuOrButton(dto), "删除成功！");
    }

    @PostMapping("/menuTree")
    @ApiOperation(value = "角色权限树")
    public ResponseWrap<MenuTreeVO> menuTree(@Validated @RequestBody RoleIdDTO dto) {
        return menuService.menuTree(dto);
    }


    @PostMapping("/updateRoleMenu")
    @ApiOperation("修改角色权限")
    public ResponseWrap<Boolean> updateRoleMenu(@Validated @RequestBody UpdateRoleMenuDTO dto) {
        return menuService.updateRoleMenu(dto);
    }

    @PostMapping("/listMenus")
    @ApiOperation("获取用户权限列表")
    public ResponseWrap<List<UserMenuVO>> listMenus(@Validated @RequestBody MenuListDTO dto){
        return menuService.listMenus(dto);
    }

    @PostMapping("/allMenu")
    @ApiOperation("全部菜单")
    public ResponseWrap<MenuVo> allMenu() {
        return menuService.allMenu();
    }
}
