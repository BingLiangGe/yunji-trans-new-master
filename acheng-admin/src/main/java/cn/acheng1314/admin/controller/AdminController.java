package cn.acheng1314.admin.controller;

import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.system.dto.AdminUserDTO;
import cn.acheng1314.system.dto.AdminUserPageDTO;
import cn.acheng1314.system.dto.AdminUserQueryOneDTO;
import cn.acheng1314.system.dto.UpdateAdminUserDTO;
import cn.acheng1314.system.entity.SysAdminUser;
import cn.acheng1314.system.feign.RemoteSysAdminUserService;
import cn.acheng1314.system.vo.AdminUserInfoVO;
import cn.acheng1314.system.vo.AdminUserVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sys/admin")
@Api("管理员用户相关")
@AllArgsConstructor
public class AdminController {

    private final RemoteSysAdminUserService remoteSysAdminUserService;

    @PostMapping(value = "/getAdminUserByUserName", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @ApiOperation(value = "根据用户名获取用户")
    public ResponseWrap<SysAdminUser> getAdminUserByUserName(@Validated @RequestBody AdminUserQueryOneDTO dto) {
        return remoteSysAdminUserService.getAdminUserByUserName(dto);
    }

    @PostMapping(value = "/update", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @ResponseBody
    @ApiOperation(value = "系统用户修改")
    public ResponseWrap<Boolean> update(@RequestBody UpdateAdminUserDTO dto) {
        return remoteSysAdminUserService.update(dto);
    }

    @PostMapping(value = "/addAdmin", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @ResponseBody
    @ApiOperation(value = "添加用户")
    public ResponseWrap<Boolean> addAdmin(@RequestBody AdminUserDTO dto) {
        return remoteSysAdminUserService.addAdmin(dto);
    }

    @PostMapping(value = "/{username}", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @ResponseBody
    @ApiOperation(value = "根据管理员用户名获取管理员信息")
    public ResponseWrap<AdminUserInfoVO> getAdmin(@PathVariable("username") String username) throws NotFoundException {
        return remoteSysAdminUserService.getAdmin(username);
    }

    @PostMapping("/page")
    @ApiOperation(value = "管理员列表")
    public ResponseWrap<PageVo<AdminUserVO>> page(@Validated @RequestBody AdminUserPageDTO dto) {
        return remoteSysAdminUserService.page(dto);
    }


}
