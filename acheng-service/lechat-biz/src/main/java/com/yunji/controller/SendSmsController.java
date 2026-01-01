package com.yunji.controller;


import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.push.dto.SmsCodeDTO;
import cn.acheng1314.push.feign.RemotePushApi;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 短信验证码接口
 */

@RestController
@RequestMapping("/sms")
@Api(tags = "短信验证码")
@Slf4j
public class SendSmsController {

    @Autowired
    private RemotePushApi remotePushApi;

    @ApiOperation(value = "发送短信验证码", notes = "发送短信验证码", httpMethod = "POST")
    @PostMapping(value = "/smsCode", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ResponseWrap<Boolean> sendSmsCode(SmsCodeDTO smsCodeDTO) {
        return remotePushApi.sendSmsCode(smsCodeDTO);
    }


}
