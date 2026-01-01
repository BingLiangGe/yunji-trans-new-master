package cn.acheng1314.system.controller;

import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.system.dto.AdminUserDTO;
import cn.acheng1314.system.dto.AdminUserPageDTO;
import cn.acheng1314.system.dto.AdminUserQueryOneDTO;
import cn.acheng1314.system.dto.UpdateAdminUserDTO;
import cn.acheng1314.system.entity.SysAdminUser;
import cn.acheng1314.system.service.IAdminUserService;
import cn.acheng1314.system.vo.AdminUserInfoVO;
import cn.acheng1314.system.vo.AdminUserVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
@RequestMapping("/sys/admin")
@Api(description = "系统用户相关访问")
public class SysAdminUserController {

    @Autowired
    private IAdminUserService adminUserService;


    @PostMapping(value = "/getAdminUserByUserName", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @ApiOperation(value = "根据用户名获取用户")
    public ResponseWrap<SysAdminUser> getAdminUserByUserName(@Validated @RequestBody AdminUserQueryOneDTO dto) {
        return ResponseWrap.<SysAdminUser>instance().wrap(adminUserService.getOne(Wrappers.<SysAdminUser>lambdaQuery().eq(SysAdminUser::getUsername, dto.getUsername())), "获取用户成功");
    }


    @GetMapping(value = "/getAdminUserById/{userId}")
    @ApiOperation(value = "根据Id获取用户")
    public ResponseWrap<SysAdminUser> getAdminUserById(@PathVariable("userId") Long userId) {
        return ResponseWrap.<SysAdminUser>instance().wrap(adminUserService.getById(userId), "获取用户成功");
    }


    @PostMapping(value = "/update", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @ResponseBody
    @ApiOperation(value = "系统用户修改")
    public ResponseWrap<Boolean> update(@RequestBody UpdateAdminUserDTO dto) {
        try {
            Boolean result = adminUserService.updateOneUser(dto);
            if (result) {
                return ResponseWrap.<Boolean>instance().wrap(Boolean.TRUE, "修改用户成功");
            }
        } catch (Exception e) {
            log.error("系统管理 -> 修改用户失败", e);
            if (e instanceof DuplicateKeyException) {
                if (e.toString().contains("unq_username")) {
                    return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "用户名已存在!");
                }
                if (e.toString().contains("unq_mobile")) {
                    return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "手机号码已存在!");
                }
            }
        }
        return ResponseWrap.<Boolean>instance().wrap(Boolean.FALSE, "修改用户失败");
    }

    @PostMapping(value = "/addAdmin", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @ResponseBody
    @ApiOperation(value = "添加用户")
    public ResponseWrap<Boolean> addAdmin(@RequestBody AdminUserDTO dto) {
        try {
            Boolean result = adminUserService.addOneUser(dto);
            if (result) {
                return ResponseWrap.<Boolean>instance().wrap(Boolean.TRUE, "添加用户成功!");
            }
        } catch (Exception e) {
            log.error("系统管理 -> 添加用户失败", e);
            if (e instanceof DuplicateKeyException) {
                if (e.toString().contains("unq_username")) {
                    return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "用户名已存在!");
                }
                if (e.toString().contains("unq_mobile")) {
                    return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "手机号码已存在!");
                }
            }
        }
        return ResponseWrap.<Boolean>instance().wrap(Boolean.FALSE, "添加用户失败");
    }

    @PostMapping(value = "/{username}", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @ResponseBody
    @ApiOperation(value = "根据管理员用户名获取管理员信息")
    public ResponseWrap<AdminUserInfoVO> getAdmin(@PathVariable("username") String username) throws NotFoundException {
        return ResponseWrap.<AdminUserInfoVO>instance().wrap(adminUserService.getAdminUserInfo(username), "获取管理员用户信息成功");
    }

    @PostMapping("/page")
    @ApiOperation(value = "管理员列表")
    public ResponseWrap<PageVo<AdminUserVO>> page(@Validated @RequestBody AdminUserPageDTO dto) {
        return adminUserService.userPage(dto);
    }


}
