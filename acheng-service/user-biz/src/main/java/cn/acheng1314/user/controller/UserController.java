package cn.acheng1314.user.controller;

import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.EncryptUtils;
import cn.acheng1314.config.SaltConfig;
import cn.acheng1314.user.constant.UserConstants;
import cn.acheng1314.user.dto.*;
import cn.acheng1314.user.entity.User;
import cn.acheng1314.user.service.IUserService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.sql.DataSource;
import java.util.List;

@RestController
@RequestMapping("/user")
@Api(description = "系统用户相关访问")
public class UserController {

    @Autowired
    private IUserService userService;

    @Autowired
    private SaltConfig saltConfig;

    @Autowired
    private DataSource dataSource;

    /*@PostMapping(value = "/login", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @ResponseBody
    @ApiOperation(value = "用户登录")
    public ResponseWrap<User> login(@RequestBody UserLoginDTO dto) throws UnauthorizedException, NotFoundException, ForbiddenException {
        return ResponseWrap<User>().wrap(userService.login(dto.getAccount(), dto.getPassword()), "登录成功");
    }*/


    @PostMapping(value = "/register", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @ApiOperation(value = "用户注册")
    public ResponseWrap<Void> register(@Validated @RequestBody UserRegisterDTO dto) throws Exception {
        boolean result = userService.register(dto);
        if (result) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.OK, "用户注册成功");
        }
        return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.INTERNAL_SERVER_ERROR, "用户注册失败");
    }

    @PostMapping(value = "/autoRegister", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @ApiOperation(value = "用户注册")
    public ResponseWrap<User> autoRegister(@Validated @RequestBody UserAutoRegisterDTO dto) throws Exception {
        User user = userService.autoRegister(dto);
        if (user != null) {
            return ResponseWrap.<User>instance().wrap(user, "用户注册成功");
        }
        return ResponseWrap.<User>instance().initHttpCode(HttpStatus.INTERNAL_SERVER_ERROR, "用户注册失败");
    }

    @PostMapping(value = "/list", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @ResponseBody
    @ApiOperation(value = "获取用户列表")
    public ResponseWrap<PageVo<User>> list(@Validated @RequestBody UserListDTO dto) {
        IPage<User> page = userService.page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<User>lambdaQuery()
                        .eq(StringUtils.isNotBlank(dto.getMobile()), User::getMobile, dto.getMobile())
                        .eq(StringUtils.isNotBlank(dto.getNickName()), User::getNickName, dto.getNickName())
                        .eq(dto.getSex() != null, User::getSex, dto.getSex())
                        .ge(dto.getCreateTimeStart() != null, User::getCreateTime, dto.getCreateTimeStart())
                        .le(dto.getCreateTimeEnd() != null, User::getCreateTime, dto.getCreateTimeEnd()));
        return ResponseWrap.<User>instance().coverToPage(page, "获取用户列表成功");
    }

    @PostMapping(value = "/listUserByIds", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @ApiOperation(value = "根据ID列表获取用户列表")
    public ResponseWrap<List<User>> listUserByIds(@Validated @RequestBody UserListByIdsDTO dto) {
        return ResponseWrap.<User>instance().list(userService.list(Wrappers.<User>lambdaQuery()
                .in(User::getId, dto.getUserIds())), "获取用户列表成功");
    }


    @PostMapping(value = "/getUserById", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @ApiOperation(value = "根据用户ID获取用户")
    public ResponseWrap<User> getUserById(@Validated(UserQueryDTO.queryById.class) @RequestBody UserQueryDTO dto) {
        return ResponseWrap.<User>instance().wrap(userService.getOne(Wrappers.<User>lambdaQuery()
                .eq(User::getId, dto.getId())), "获取用户成功");
    }


    @PostMapping(value = "/getUserByMobile", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @ApiOperation(value = "根据手机号获取用户")
    public ResponseWrap<User> getUserByMobile(@Validated(UserQueryDTO.queryByMobile.class) @RequestBody UserQueryDTO dto) {
        return ResponseWrap.<User>instance().wrap(userService.getOne(Wrappers.<User>lambdaQuery()
                .eq(User::getMobile, dto.getMobile())), "获取用户成功");
    }


    @PostMapping(value = "/delete")
    @ApiOperation(value = "删除用户")
    public ResponseWrap<Void> delete(@Validated @RequestBody UserDeleteDTO dto) throws NotFoundException {
        int result = userService.deleteUser(dto.getId());
        if (result > 0) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.OK, "删除用户成功");
        }
        return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.INTERNAL_SERVER_ERROR, "删除用户失败");
    }


    @PostMapping(value = "/update")
    @ApiOperation(value = "修改用户")
    public ResponseWrap<Void> update(@Validated @RequestBody UserEditDTO dto) {
        boolean result = userService.update(
                Wrappers.<User>lambdaUpdate()
                        .set(StringUtils.isNotBlank(dto.getMobile()), User::getMobile, dto.getMobile())
                        .eq(User::getId, dto.getId()));
        if (result) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.OK, "修改用户成功");
        }
        return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.INTERNAL_SERVER_ERROR, "修改用户失败");
    }


    @PostMapping(value = "/resetPassword")
    @ApiOperation(value = "重置密码")
    public ResponseWrap<Void> resetPassword(@Validated @RequestBody UserResetPasswordDTO dto) {
        boolean result = userService.update(
                Wrappers.<User>lambdaUpdate()
                        .set(User::getPassword, EncryptUtils.encryptPassword(UserConstants.DEFAULT_PASSWORD, saltConfig.getSalt()))
                        .eq(User::getId, dto.getId()));
        if (result) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.OK, "重置密码成功");
        }
        return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.INTERNAL_SERVER_ERROR, "重置密码失败");
    }

}
