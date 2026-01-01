package cn.acheng1314.push.controller;


import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.push.dto.SmsCodeDTO;
import cn.acheng1314.push.service.IPushSmsWrapService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 短信验证码接口
 */

@RestController
@RequestMapping("/sms")
@Api(tags = "短信验证码")
@Slf4j
public class SendSmsController {
    @Autowired
    private IPushSmsWrapService pushSmsWrapService;

    @ApiOperation(value = "发送短信验证码", notes = "发送短信验证码", httpMethod = "POST")
    @PostMapping(value = "/smsCode", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    @ResponseBody
    public ResponseWrap<Boolean> sendSmsCode(@Validated(SmsCodeDTO.send.class) @RequestBody SmsCodeDTO smsCodeDTO) {
        return pushSmsWrapService.sendCode(smsCodeDTO);
    }

    @ApiOperation("获取短信验证码")
    @PostMapping(value = "/getCode", produces = MediaType.APPLICATION_JSON_UTF8_VALUE)
    public ResponseWrap<String> getCode(@Validated(SmsCodeDTO.get.class) @RequestBody SmsCodeDTO smsCodeDTO) {
        return pushSmsWrapService.getCode(smsCodeDTO);
    }



}
