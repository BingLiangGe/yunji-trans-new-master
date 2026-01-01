package cn.acheng1314.push.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.push.dto.SmsCodeDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

@FeignClient(contextId = "remotePushService", value = "acheng-push")
public interface RemotePushApi {

    /**
     * 短信验证码接口
     *
     * @param smsCodeDTO
     * @return
     */
    @PostMapping("/sms/smsCode")
    @ResponseBody
    ResponseWrap<Boolean> sendSmsCode(@RequestBody SmsCodeDTO smsCodeDTO);


    @PostMapping("/sms/getCode")
    ResponseWrap<String> getCode(@RequestBody SmsCodeDTO smsCodeDTO);
}
