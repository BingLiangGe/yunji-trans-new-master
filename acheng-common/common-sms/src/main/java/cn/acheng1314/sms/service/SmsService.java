package cn.acheng1314.sms.service;

import cn.acheng1314.sms.config.AliyunSmsProperty;
import cn.acheng1314.sms.dto.SmsDTO;

/**
 * 短信服务接口
 */
public interface SmsService {

    /**
     * 发送短信验证码
     *
     * @param dto
     * @param aliyunSmsProperty
     * @return
     */
    String sendCodeMsg(SmsDTO dto, AliyunSmsProperty aliyunSmsProperty);

}
