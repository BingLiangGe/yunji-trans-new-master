package cn.acheng1314.admin.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.user.dto.*;
import cn.acheng1314.user.entity.User;
import cn.acheng1314.user.feign.RemoteUserApi;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
public class UserController {

    @Autowired
    private RemoteUserApi remoteUserApi;


    @PostMapping("/user/list")
    @ApiOperation(value = "获取用户列表")
    public ResponseWrap list(@RequestBody UserListDTO dto) {
        return remoteUserApi.list(dto);
    }

    @PostMapping(value = "/user/listUserByIds")
    @ApiOperation(value = "根据ID列表获取用户列表")
    public ResponseWrap listUserByIds(@RequestBody UserListByIdsDTO dto) {
        return remoteUserApi.listUserByIds(dto);
    }

    @PostMapping("/user/getUserById")
    @ApiOperation(value = "根据用户ID获取用户")
    public ResponseWrap<User> getUserById(@RequestBody UserQueryDTO dto) {
        return remoteUserApi.getUserById(dto);
    }

    @PostMapping(value = "/user/getUserByMobile")
    @ApiOperation(value = "根据手机号获取用户")
    public ResponseWrap<User> getUserByMobile(@RequestBody UserQueryDTO dto) {
        return remoteUserApi.getUserByMobile(dto);
    }

    @PostMapping(value = "/user/delete")
    @ApiOperation(value = "删除用户")
    public ResponseWrap delete(@RequestBody UserDeleteDTO dto) {
        return remoteUserApi.delete(dto);
    }

    @PostMapping(value = "/user/update")
    @ApiOperation(value = "修改用户")
    public ResponseWrap update(@RequestBody UserEditDTO dto) {
        return remoteUserApi.update(dto);
    }

    @PostMapping(value = "/user/resetPassword")
    @ApiOperation(value = "重置密码")
    public ResponseWrap resetPassword(@RequestBody UserResetPasswordDTO dto) {
        return remoteUserApi.resetPassword(dto);
    }
}
