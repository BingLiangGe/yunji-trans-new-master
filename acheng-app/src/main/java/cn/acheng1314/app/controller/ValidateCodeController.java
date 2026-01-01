package cn.acheng1314.app.controller;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.RedisKeyFormatUtil;
import cn.acheng1314.app.security.core.properties.SecurityConstants;
import cn.acheng1314.app.vo.BindingDeviceResponseVO;
import cn.acheng1314.app.vo.BindingDeviceVO;
import cn.acheng1314.app.vo.SmsCodeVO;
import cn.acheng1314.device.dto.CloudManagerDeviceMatchDTO;
import cn.acheng1314.device.feign.RemoteCloudManagerDeviceApi;
import cn.acheng1314.push.dto.SmsCodeDTO;
import cn.acheng1314.push.feign.RemotePushApi;
import cn.acheng1314.sms.config.PushConstants;
import cn.acheng1314.sms.enums.SMSSignEnum;
import cn.acheng1314.sms.enums.SMSTypeCodeEnum;
import cn.acheng1314.user.dto.CloudManagerUserDTO;
import cn.acheng1314.user.entity.CloudManagerUser;
import cn.acheng1314.user.enums.RegisterTypeEnum;
import cn.acheng1314.user.feign.RemoteCloudManagerUserApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

/**
 * 生成校验码的请求处理器
 *
 * @author guaniuqaq
 *
 */
@Slf4j
@RestController
public class ValidateCodeController {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private RemotePushApi remotePushApi;

    @Autowired
    private RemoteCloudManagerDeviceApi remoteCloudManagerDeviceApi;

    @Autowired
    private RemoteCloudManagerUserApi remoteCloudManagerUserApi;



    /**
     * 创建验证码
     * @throws Exception
     */
    @PostMapping(SecurityConstants.DEFAULT_VALIDATE_CODE_URL_PREFIX)
    public ResponseWrap<Boolean> createCode(@RequestBody SmsCodeVO dto)
            throws Exception {
        Long expire = redisTemplate.getExpire(RedisKeyFormatUtil.generateSmsKey(PushConstants.serviceName, dto.getUserAccount(), SMSTypeCodeEnum.REGISTER.getCode()));

        //设定60s间隔时间
        if (!Objects.equals(expire, null) && expire > 300 - 60) {
            throw new ValidFailedException("请于60秒后重新获取验证码");
        }

        SmsCodeDTO smsCodeDTO = new SmsCodeDTO();
        smsCodeDTO.setCodeSign(SMSSignEnum.SIGN_BODY3.getCode());
        smsCodeDTO.setPhone(dto.getUserAccount());
        smsCodeDTO.setCountryCode(dto.getCountryCode());
        smsCodeDTO.setSmsType(SMSTypeCodeEnum.REGISTER.getKey());
        ResponseWrap<Boolean> smsResult = remotePushApi.sendSmsCode(smsCodeDTO);
        log.info("----------登陆发送短信验证码，手机号为{},  短信发送状态{}", dto.getUserAccount(), smsResult.getCode());
        return smsResult;
    }

    /**
     * 校验验证码并且绑定
     * @param vo
     * @return
     */
    @PostMapping(SecurityConstants.VALIDATE_CODE_BINDING_URL_PREFIX)
    public ResponseWrap<BindingDeviceResponseVO> bindingByCode(@RequestBody BindingDeviceVO vo){
        if (StringUtils.isEmpty(vo.getMobile())) {
            throw new BusinessException("手机号不能为空");
        }
        SmsCodeDTO smsCodeDTO = new SmsCodeDTO();
        smsCodeDTO.setPhone(vo.getMobile());
        smsCodeDTO.setSmsType(SMSTypeCodeEnum.REGISTER.getKey());
        ResponseWrap<String> codeResponse = remotePushApi.getCode(smsCodeDTO);
        if (codeResponse.getCode().equals(HttpStatus.NOT_FOUND.value())) {
            throw new BusinessException("验证码已过期，请重新获取");
        }
        if (!codeResponse.getCode().equals(HttpStatus.OK.value())) {
            throw new BusinessException(codeResponse.getMsg());
        }
        this.validateCode(vo.getCode(), codeResponse.getData());
        redisTemplate.delete(RedisKeyFormatUtil.generateSmsKey(PushConstants.serviceName, vo.getMobile(), SMSTypeCodeEnum.REGISTER.getCode()));

        //模拟登陆
        CloudManagerUserDTO cloudManagerUserDTO = new CloudManagerUserDTO();
        cloudManagerUserDTO.setUserAccount(vo.getMobile());
        cloudManagerUserDTO.setRegisterTypeEnum(RegisterTypeEnum.CODE);
        ResponseWrap<CloudManagerUser> login = remoteCloudManagerUserApi.login(cloudManagerUserDTO);
        if (!Objects.equals(login.getCode(), HttpStatus.OK.value())){
            return ResponseWrap.<BindingDeviceResponseVO>instance().initHttpCode(HttpStatus.BAD_REQUEST, login.getMsg());
        }
        CloudManagerUser data = login.getData();

        //绑定设备
        remoteCloudManagerDeviceApi.matchUser(CloudManagerDeviceMatchDTO.builder().needPush(Boolean.TRUE).deviceTag(vo.getDeviceTag()).userAccount(vo.getMobile()).build());

        BindingDeviceResponseVO responseVO = new BindingDeviceResponseVO();
        responseVO.setMobile(vo.getMobile());
        responseVO.setImgUrl(data.getHeadImgUrl());
        responseVO.setUsername(data.getUsername());
        return ResponseWrap.<BindingDeviceResponseVO>instance().ok(responseVO);
    }

    public void validateCode(String requestCode, String code) {

        if (StringUtils.isEmpty(requestCode)) {
            throw new BusinessException("验证码不能为空");
        }

        if (Objects.equals(code, null)) {
            throw new BusinessException("验证码不存在");
        }

        if (!Objects.equals(code, requestCode)) {
            throw new BusinessException("验证码不匹配");
        }
    }
}
