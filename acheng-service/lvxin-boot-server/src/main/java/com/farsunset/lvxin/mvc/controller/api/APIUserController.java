/*
 * Copyright 2013-2019 Xia Jun(3979434@qq.com).
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 ***************************************************************************************
 *                                                                                     *
 *                        Website : http://www.farsunset.com                           *
 *                                                                                     *
 ***************************************************************************************
 */
package com.farsunset.lvxin.mvc.controller.api;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.push.dto.SmsCodeDTO;
import cn.acheng1314.push.feign.RemotePushApi;
import com.farsunset.lvxin.model.User;
import com.farsunset.lvxin.model.dto.BaseResult;
import com.farsunset.lvxin.model.dto.req.LoginSmsDTO;
import com.farsunset.lvxin.mvc.annotation.AccessToken;
import com.farsunset.lvxin.mvc.annotation.TokenAccount;
import com.farsunset.lvxin.service.AccessTokenService;
import com.farsunset.lvxin.service.OrganizationService;
import com.farsunset.lvxin.service.UserService;
import com.farsunset.lvxin.util.Constants;
import com.farsunset.lvxin.util.TabSuffixUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

@RestController
@RequestMapping("/api/user")
public class APIUserController {

    @Resource
    private UserService userService;
    @Resource
    AccessTokenService accessTokenService;

    @Resource
    private OrganizationService organizationService;

    @Autowired
    private RemotePushApi pushApi;


    @GetMapping(value = "/{account}")
    public BaseResult detailed(@PathVariable String account) {
        User user = userService.get(account);
        if (user == null) {
            return BaseResult.make(HttpStatus.NOT_FOUND.value());
        }
        return BaseResult.makeData(user);
    }

    @PostMapping(value = "/login")
    public BaseResult login(User user) {

        String password = user.getPassword();

        User target = userService.get(user.getAccount());

        if (target == null) {
            return BaseResult.make(HttpStatus.NOT_FOUND.value());
        }

        if (target.isDisabled()) {
            return BaseResult.make(HttpStatus.LOCKED.value());
        }

        if (!password.equalsIgnoreCase(target.getPassword())) {
            return BaseResult.make(HttpStatus.FORBIDDEN.value());
        }
        BaseResult result = new BaseResult();
        result.setData(target);
        result.setToken(accessTokenService.generate(target.getAccount()));
        return result;
    }

    /**
     * 创建用户，如果密码不为空，则直接进行md5生成，否则默认 000000 密码
     *
     * @param user
     * @return
     */
    @PostMapping(value = "/add")
    public @ResponseBody
    BaseResult add(User user) {
        if (null == user.getCode() && !organizationService.isExist(user.getCode())) {
            return BaseResult.make(HttpStatus.NOT_FOUND.value());
        }

        if (userService.isExist(user.getAccount())) {
            return BaseResult.make(HttpStatus.CONFLICT.value());
        }
        if (StringUtils.isNotBlank(user.getPassword())) {
            user.setPassword(DigestUtils.md5DigestAsHex(user.getPassword().getBytes(StandardCharsets.UTF_8)));
        } else {
            user.setPassword(DigestUtils.md5DigestAsHex(Constants.DEF_PASSWORD.getBytes(StandardCharsets.UTF_8)));
        }
        user.setTelephone(user.getAccount());
        user.setTbSuffix(TabSuffixUtils.getTbSuffix());
        userService.save(user);

        return BaseResult.make();
    }

    /**
     * 验证码登录
     *
     * @param dto
     * @return
     */
    @PostMapping(value = "/loginSms")
    public BaseResult loginSms(@RequestBody LoginSmsDTO dto) {
        User target = userService.get(dto.getMobile());
        if (target == null) {
            return BaseResult.make(HttpStatus.NOT_FOUND.value());
        }
        if (target.isDisabled()) {
            return BaseResult.make(HttpStatus.LOCKED.value());
        }

        SmsCodeDTO smsCodeDTO = new SmsCodeDTO();
        smsCodeDTO.setCodeSign(2);
        smsCodeDTO.setPhone(dto.getMobile());
        smsCodeDTO.setCountryCode(dto.getCountryCode());
        ResponseWrap<String> code = pushApi.getCode(smsCodeDTO);
        if (HttpStatus.OK.value() != code.getCode()) {
            return BaseResult.make(code.getCode());
        }

        if (!code.getData().equals(dto.getSmsCode())) {
            return BaseResult.make(HttpStatus.BAD_REQUEST.value());
        }

        BaseResult result = new BaseResult();
        result.setData(target);
        result.setToken(accessTokenService.generate(target.getAccount()));
        return result;
    }

    @PostMapping("/pushSms")
    @ResponseBody
    public BaseResult pushSms(SmsCodeDTO smsCodeDTO) {
        smsCodeDTO.setCodeSign(2);
        ResponseWrap<Boolean> responseWrap = pushApi.sendSmsCode(smsCodeDTO);
        if (HttpStatus.OK.value() == responseWrap.getCode()) {
            return BaseResult.make();
        }
        return BaseResult.make(responseWrap.getCode());
    }

    @PostMapping("/validSms")
    @ResponseBody
    public BaseResult validSms(String smsCode, String countryCode, Integer smsType, String mobile) {
        SmsCodeDTO smsCodeDTO = new SmsCodeDTO();
        smsCodeDTO.setCodeSign(2);
        smsCodeDTO.setPhone(mobile);
        smsCodeDTO.setCountryCode(countryCode);
        smsCodeDTO.setSmsType(smsType);
        ResponseWrap<String> codeWrap = pushApi.getCode(smsCodeDTO);
        if (HttpStatus.OK.value() != codeWrap.getCode()) {
            return BaseResult.make(codeWrap.getCode());
        }

        if (codeWrap.getData().equals(smsCode)) {
            return BaseResult.make(HttpStatus.OK.value());
        }

        return BaseResult.make(HttpStatus.BAD_REQUEST.value());
    }

    /**
     * 创建用户，如果密码不为空，则直接进行md5生成，否则默认 000000 密码
     *
     * @param user
     * @return
     */
    @PostMapping(value = "/smsAdd")
    public @ResponseBody
    BaseResult smsAdd(User user, String smsCode, String countryCode) {
        SmsCodeDTO smsCodeDTO = new SmsCodeDTO();
        smsCodeDTO.setCodeSign(2);
        smsCodeDTO.setSmsType(1);
        smsCodeDTO.setPhone(user.getAccount());
        smsCodeDTO.setCountryCode(countryCode);
        ResponseWrap<String> code = pushApi.getCode(smsCodeDTO);
        if (HttpStatus.OK.value() != code.getCode()) {
            return BaseResult.make(code.getCode());
        }

        if (!code.getData().equals(smsCode)) {
            return BaseResult.make(HttpStatus.BAD_REQUEST.value());
        }

        if (null == user.getCode() && !organizationService.isExist(user.getCode())) {
            return BaseResult.make(HttpStatus.NOT_FOUND.value());
        }

        if (userService.isExist(user.getAccount())) {
            return BaseResult.make(HttpStatus.CONFLICT.value());
        }
        if (StringUtils.isNotBlank(user.getPassword())) {
            user.setPassword(DigestUtils.md5DigestAsHex(user.getPassword().getBytes(StandardCharsets.UTF_8)));
        } else {
            user.setPassword(DigestUtils.md5DigestAsHex(Constants.DEF_PASSWORD.getBytes(StandardCharsets.UTF_8)));
        }
        user.setTbSuffix(TabSuffixUtils.getTbSuffix());
        userService.save(user);

        return BaseResult.make();
    }

    @GetMapping(value = "/logout")
    public BaseResult logout(@AccessToken String token) {
        accessTokenService.delete(token);
        return BaseResult.make();
    }


    @PatchMapping(value = "/password")
    public BaseResult password(String oldPassword, String newPassword, @TokenAccount String account) {
        User target = userService.get(account);
        if (!Objects.equals(target.getPassword(), oldPassword)) {
            return BaseResult.make(HttpStatus.FORBIDDEN.value());
        }

        target.setPassword(newPassword);
        userService.updateQuietly(target);
        return BaseResult.make();
    }

    @PostMapping(value = "/resetPwd")
    public BaseResult resetPwd(String newPassword, @TokenAccount String account, String smsCode, String countryCode) {
        User target = userService.get(account);

        SmsCodeDTO smsCodeDTO = new SmsCodeDTO();
        smsCodeDTO.setCodeSign(2);
        smsCodeDTO.setPhone(target.getAccount());
        smsCodeDTO.setCountryCode(countryCode);
        smsCodeDTO.setSmsType(5);
        ResponseWrap<String> codeWrap = pushApi.getCode(smsCodeDTO);
        if (HttpStatus.OK.value() != codeWrap.getCode()) {
            return BaseResult.make(codeWrap.getCode());
        }

        if (!codeWrap.getData().equals(smsCode)) {
            return BaseResult.make(HttpStatus.BAD_REQUEST.value());
        }

        target.setPassword(newPassword);
        userService.updateQuietly(target);
        return BaseResult.make();
    }
}
