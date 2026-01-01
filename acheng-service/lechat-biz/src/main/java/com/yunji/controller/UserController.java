package com.yunji.controller;

import acheng1314.cn.exceptions.NotFoundException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yunji.common.exception.BindApiException;
import com.yunji.common.vo.Result;
import com.yunji.common.vo.ResultVO;
import com.yunji.dto.LoginWithCodeDTO;
import com.yunji.dto.SearchDto;
import com.yunji.dto.UserHeadImageUpdateDTO;
import com.yunji.dto.UserInfoDto;
import com.yunji.forms.*;
import com.yunji.service.UserService;
import com.yunji.utils.HttpContextUtils;
import com.yunji.utils.ResultUtil;
import com.yunji.vo.UserInfoVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

@Api(tags = "用户模块")
@Slf4j
@RequestMapping("/user")
@RestController
@AllArgsConstructor
public class UserController<T> {


    private ObjectMapper objectMapper;
//	@Autowired
//	private ImUserCreateClient imClient;

    @Autowired
    private UserService userService;

    @ApiOperation(value = "登录", httpMethod = "POST")
    @RequestMapping("/login")
    @ResponseBody
    public ResponseEntity<ResultVO> login(@Valid LoginPwdForm loginForm, BindingResult vresult) throws JsonProcessingException {
        //验证数据绑定
        if (vresult.hasErrors()) {

            throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
        }

        HttpServletRequest request = HttpContextUtils.getHttpServletRequest();
        String deviceId = request.getHeader("deviceId");
        log.info("登录,参数{},deviceId={}", objectMapper.writeValueAsString(loginForm), deviceId);
        ResultVO result = userService.userLogin(loginForm.getPhone(), loginForm.getPassWord(), loginForm.getDeviceId());
        if (result.getCode() == 200 || result.getCode() == 1) {
            log.info("登录成功");
        } else {
            log.info("登录失败");
        }

        return ResponseEntity.ok(result);

    }


    @ApiOperation(value = "验证码登录", httpMethod = "POST")
    @PostMapping("/loginWithCode")
    public ResponseEntity<ResultVO> loginWithCode(@Validated LoginWithCodeDTO dto) throws NotFoundException {
        HttpServletRequest request = HttpContextUtils.getHttpServletRequest();
        String deviceId = request.getHeader("deviceId");
        log.info("验证码登录,参数{},deviceId={}", dto, deviceId);
        ResultVO result = userService.userLoginByCode(dto.getPhone(), dto.getCode(), dto.getDeviceId());
        if (result.getCode() == 200 || result.getCode() == 1) {
            log.info("登录成功");
        } else {
            log.info("登录失败");
        }

        return ResponseEntity.ok(result);
    }


    @ApiOperation(value = "用户注册", notes = "手机、验证码、密码注册", httpMethod = "POST")
    @RequestMapping("/register")
    @ResponseBody
    public ResponseEntity<ResultVO> registerWithCode(@Valid RegisterCodeForm regForm, BindingResult vresult) {
        //验证数据绑定
        if (vresult.hasErrors()) {

            throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
        }
        log.info("用户注册");
        ResultVO uservo = userService.userRegister(regForm.getCountryName(), regForm.getCountryCode(), regForm.getPhone(), regForm.getCode(), regForm.getPassWord(), regForm.getDeviceId());

        log.info("用户注册成功");
        return ResponseEntity.ok(ResultUtil.success());
    }

    @ApiOperation(value = "验证登录账号是否已注册", notes = "验证登录账号是否已注册,false未注册,true已注册", httpMethod = "POST")
    @RequestMapping("/mobileExistReg")
    @ResponseBody
    public ResponseEntity<ResultVO> verifyMobile(@Valid VerifyMobileForm ver, BindingResult vresult) {
        //验证数据绑定
        if (vresult.hasErrors()) {

            throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
        }
        log.info("用户验证登录账号是否已注册");
        boolean vlogin = userService.verifyLoginName(ver.getPhone());
        if (vlogin) {
            return ResponseEntity.ok(ResultUtil.success());
        }
        return ResponseEntity.ok(ResultUtil.error());
    }

    // @ApiOperation(value = "注销用户", notes = "用户注销,true为真,false为假", httpMethod = "POST")
    // @RequestMapping("/cancel")
    // @ResponseBody
    public ResponseEntity<ResultVO> cancel() {

        HttpServletRequest request = HttpContextUtils.getHttpServletRequest();
        String token = request.getHeader("token");
        log.info("注销用户token={}", token);
        boolean cancelReg = userService.userCancel(token);
        if (cancelReg) {
            log.info("用户注销成功");
            return ResponseEntity.ok(ResultUtil.success());
        }
        log.info("用户注销失败");
        return ResponseEntity.ok(ResultUtil.error());
    }

    @ApiOperation(value = "用户退出登录", notes = "用户退出登录", httpMethod = "POST")
    @RequestMapping("/loginOut")
    public ResponseEntity<ResultVO> loginOut() {
        HttpServletRequest request = HttpContextUtils.getHttpServletRequest();
        String token = request.getHeader("token");
        log.info("用户退出登录token={}", token);
        boolean cancelReg = userService.userLoginOut(token);
        if (cancelReg) {
            log.info("用户成功退出登录");
            return ResponseEntity.ok(ResultUtil.success());
        }
        log.info("用户退出登录失败");
        return ResponseEntity.ok(ResultUtil.error());
    }

    @ApiOperation(value = "重置修改密码", notes = "重置修改密码", httpMethod = "POST")
    @RequestMapping("/resetPassword")
    public ResponseEntity<ResultVO> modifyPassword(@Valid LoginPwdForm loginForm, BindingResult vresult) throws JsonProcessingException {
        //验证数据绑定
        if (vresult.hasErrors()) {

            throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
        }
        HttpServletRequest request = HttpContextUtils.getHttpServletRequest();
//		String token= request.getHeader("token");
        log.info("重置修改密码{}", objectMapper.writeValueAsString(loginForm));
        boolean cancelReg = userService.resetLoginPassword(loginForm.getPhone(), loginForm.getCode(), loginForm.getPassWord());
        if (cancelReg) {
            log.info("密码修改成功");
            return ResponseEntity.ok(ResultUtil.success());
        }
        log.info("密码修改失败");
        return ResponseEntity.ok(ResultUtil.error());
    }

    @ApiOperation(value = "修改用户信息", notes = "修改用户信息", httpMethod = "POST")
    @RequestMapping("/modifyInfo")
    public ResponseEntity<ResultVO> modifyUserInfo(@Valid UserInfoForm info, BindingResult vresult) throws JsonProcessingException {
        //验证数据绑定
        if (vresult.hasErrors()) {

            throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());

        }
        HttpServletRequest request = HttpContextUtils.getHttpServletRequest();
        String token = request.getHeader("token");
        Result<Boolean> result = new Result<Boolean>();
        UserInfoDto dto = new UserInfoDto();
        BeanUtils.copyProperties(info, dto);
        dto.setToken(token);
        log.info("修改用户信息={}", objectMapper.writeValueAsString(info));
        boolean modify = userService.modifyMemberInfo(dto);
        if (modify) {
            log.info("用户信息修改成功");
            return ResponseEntity.ok(ResultUtil.success());
        }
        log.info("用户信息修改失败");
        return ResponseEntity.ok(ResultUtil.error());
    }

    @ApiOperation(value = "修改用户昵称", notes = "修改用户昵称", httpMethod = "POST")
    @RequestMapping("/modifyNick")
    public ResponseEntity<ResultVO> modifyUserInfo(@Valid UserNickForm info, BindingResult vresult) throws JsonProcessingException {
        //验证数据绑定
        if (vresult.hasErrors()) {

            throw new BindApiException(HttpStatus.BAD_REQUEST.value(), vresult.getAllErrors().get(0).getDefaultMessage());
        }
        HttpServletRequest request = HttpContextUtils.getHttpServletRequest();
        String token = request.getHeader("token");
        Result<Boolean> result = new Result<Boolean>();
        UserInfoDto dto = new UserInfoDto();
        dto.setNick(info.getNick());
        dto.setToken(token);
        log.info("用户修改昵称,{}", objectMapper.writeValueAsString(info));
        boolean modify = userService.modifyMemberInfo(dto);
        if (modify) {
            log.info("用户修改昵称成功");
            return ResponseEntity.ok(ResultUtil.success());
        }
        log.info("用户修改昵称失败");
        return ResponseEntity.ok(ResultUtil.error());
    }

    @ApiOperation(value = "修改用户头像", notes = "修改用户头像", httpMethod = "POST")
    @PostMapping("/modifyHeadImage")
    public ResponseEntity<ResultVO> modifyHeadImage(@Validated UserHeadImageUpdateDTO dto) {
        HttpServletRequest request = HttpContextUtils.getHttpServletRequest();
        String token = request.getHeader("token");

        UserInfoDto infoDto = new UserInfoDto();
        infoDto.setHeadImage(dto.getHeadImage());
        infoDto.setToken(token);

        boolean modify = userService.modifyHeadImage(infoDto);
        if (modify) {
            log.info("用户修改头像成功");
            return ResponseEntity.ok(ResultUtil.success());
        }
        log.info("用户修改头像失败");
        return ResponseEntity.ok(ResultUtil.error());
    }

    @ApiOperation(value = "获取用户信息", notes = "获取用户信息", httpMethod = "POST")
    @RequestMapping("/getinfo")
    public ResponseEntity<ResultVO> getUserInfo() throws JsonProcessingException {

        HttpServletRequest request = HttpContextUtils.getHttpServletRequest();
        String token = request.getHeader("token");
        log.info("获取用户信息,参数token={}", token);
        UserInfoVo info = userService.getUserInfo(token);
        log.info("成功获取用户信息{}", objectMapper.writeValueAsString(info));

        return ResponseEntity.ok(ResultUtil.success(info));
    }

    @ApiOperation(value = "获取用户信息", notes = "获取用户信息", httpMethod = "POST")
    @RequestMapping("/getinfoByid")
    public ResponseEntity<ResultVO> getUserInfoById(String memberUid) throws JsonProcessingException {
        log.info("获取用户信息通过参数{}", memberUid);
        UserInfoVo info = userService.getUserInfoByMemberUid(memberUid);
        log.info("成功获取用户信息{}", objectMapper.writeValueAsString(info));
        return ResponseEntity.ok(ResultUtil.success(info));
    }

    @ApiOperation(value = "用户搜索", notes = "搜索用户", httpMethod = "POST")
    @RequestMapping("/search")
    public ResponseEntity<ResultVO> searchUser(@Valid SearchDto dto, BindingResult vresult) throws JsonProcessingException {
        log.info("用户搜索,参数{}", objectMapper.writeValueAsString(dto));
        List<UserInfoVo> info = userService.searchUser(dto);
        log.info("用户搜索列表{}", objectMapper.writeValueAsString(info));
        return ResponseEntity.ok(ResultUtil.success(info));
    }



}
