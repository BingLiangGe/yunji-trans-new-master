package cn.acheng1314.push.service;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.push.dto.SmsCodeDTO;

/**
 * 短信服务包装服务接口
 */
public interface IPushSmsWrapService {
    ResponseWrap<Boolean> sendCode(SmsCodeDTO smsCodeDTO);

    ResponseWrap<String> getCode(SmsCodeDTO smsCodeDTO);
}
