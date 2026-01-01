package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.admin.annotation.RefreshAuthority;
import cn.acheng1314.system.dto.*;
import cn.acheng1314.system.entity.SysRole;
import cn.acheng1314.system.feign.RemoteSysRoleApi;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sys/role")
@AllArgsConstructor
@ApiOperation("后台角色相关")
public class SysRoleController {

    @Autowired
    private RemoteSysRoleApi remoteSysRoleApi;

    @PostMapping("/addRole")
    @ApiOperation("添加角色")
    public ResponseWrap<Boolean> addRole(@Validated @RequestBody AddRoleDTO dto) {
        return remoteSysRoleApi.addRole(dto);
    }


    @PostMapping("/updateRole")
    @ApiOperation("修改角色")
    @RefreshAuthority
    public ResponseWrap<Boolean> updateRole(@Validated @RequestBody UpdateRoleDTO dto) {
        return remoteSysRoleApi.updateRole(dto);
    }

    @PostMapping("/page")
    @ApiOperation("分页查询角色")
    public ResponseWrap<PageVo<SysRole>> page(@Validated @RequestBody RolePageDTO dto) {
        return remoteSysRoleApi.page(dto);
    }

    @PostMapping("/del")
    @ApiOperation("删除角色")
    @RefreshAuthority
    public ResponseWrap<Boolean> del(@Validated @RequestBody DelRoleDTO dto) {
        return remoteSysRoleApi.del(dto);
    }

    @PostMapping("/rolePage")
    @ApiOperation("管理员的角色分页")
    public ResponseWrap<PageVo<SysRole>> rolePage(@Validated @RequestBody UserRolePageDTO dto) {
        return remoteSysRoleApi.rolePage(dto);
    }


    @PostMapping("/updateUserRole")
    @ApiOperation("修改用户角色")
    @RefreshAuthority
    public ResponseWrap<Boolean> updateUserRole(@Validated @RequestBody UpdateUserRoleDTO dto) {
        return remoteSysRoleApi.updateUserRole(dto);
    }
}
