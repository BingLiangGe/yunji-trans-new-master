package cn.acheng1314.push.service;

import cn.acheng1314.push.dto.SmsCodeDTO;

/**
 * 短信服务接口
 */
public interface IPushSmsService {

    /**
     * 发送手机验证码
     *
     * @param smsCodeDTO
     * @return
     */
    String sendCode(SmsCodeDTO smsCodeDTO);

}
