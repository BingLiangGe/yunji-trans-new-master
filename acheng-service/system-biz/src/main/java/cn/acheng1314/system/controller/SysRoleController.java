package cn.acheng1314.system.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.system.dto.*;
import cn.acheng1314.system.entity.SysRole;
import cn.acheng1314.system.service.IRoleService;
import cn.acheng1314.system.vo.UserRoleVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sys/role")
@ApiOperation("后台角色相关")
public class SysRoleController {

    @Autowired
    private IRoleService roleService;

    @PostMapping("/addRole")
    @ApiOperation("添加角色")
    public ResponseWrap<Boolean> addRole(@Validated @RequestBody AddRoleDTO dto) {
        return roleService.addRole(dto);
    }


    @PostMapping("/updateRole")
    @ApiOperation("修改角色")
    public ResponseWrap<Boolean> updateRole(@Validated @RequestBody UpdateRoleDTO dto) {
        return roleService.updateRole(dto);
    }

    @PostMapping("/page")
    @ApiOperation("分页查询角色")
    public ResponseWrap<PageVo<SysRole>> page(@Validated @RequestBody RolePageDTO dto) {
        return roleService.rolePage(dto);
    }

    @PostMapping("/del")
    @ApiOperation("删除角色")
    public ResponseWrap<Boolean> del(@Validated @RequestBody DelRoleDTO dto) {
        return roleService.delRole(dto);
    }

    @PostMapping("/rolePage")
    @ApiOperation("管理员的角色分页")
    public ResponseWrap<PageVo<UserRoleVO>> rolePage(@Validated @RequestBody UserRolePageDTO dto) {
        return roleService.userRolePage(dto);
    }


    @PostMapping("/updateUserRole")
    @ApiOperation("修改用户角色")
    public ResponseWrap<Boolean> updateUserRole(@Validated @RequestBody UpdateUserRoleDTO dto) {
        return roleService.updateUserRole(dto);
    }


}
