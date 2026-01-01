package cn.acheng1314.push.service.impl;

import cn.acheng1314.push.dto.SmsCodeDTO;
import cn.acheng1314.push.service.IPushSmsService;
import cn.acheng1314.sms.config.AliyunSmsProperty;
import cn.acheng1314.sms.dto.SmsDTO;
import cn.acheng1314.sms.enums.SMSSignEnum;
import cn.acheng1314.sms.service.SmsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 短信验证码消息服务
 */
@Service
@Slf4j
public class PushSmsServiceImpl implements IPushSmsService {
    @Autowired
    private SmsService aliSmsService;
    @Autowired
    private AliyunSmsProperty aliyunSmsProperty;

    /**
     * 发送手机短信验证码
     *
     * @param smsCodeDTO
     * @return
     */
    @Override
    public String sendCode(SmsCodeDTO smsCodeDTO) {
        SmsDTO smsDTO = new SmsDTO();
        smsDTO.setMobile(smsCodeDTO.getPhone());
        smsDTO.setCodeSign(SMSSignEnum.getSMSSignEnum(smsCodeDTO.getCodeSign()).getMessage());
        smsDTO.setSmsType(smsCodeDTO.getSmsType());
        return aliSmsService.sendCodeMsg(smsDTO, aliyunSmsProperty);
    }
}
