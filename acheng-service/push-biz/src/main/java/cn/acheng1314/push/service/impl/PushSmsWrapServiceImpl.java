package cn.acheng1314.push.service.impl;

import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.RedisKeyFormatUtil;
import cn.acheng1314.data.utils.RedisUtil;
import cn.acheng1314.push.dto.SmsCodeDTO;
import cn.acheng1314.push.service.IPushSmsWrapService;
import cn.acheng1314.sms.config.PushConstants;
import cn.acheng1314.sms.config.SubMailConfig;
import cn.acheng1314.sms.entity.SubMailInterSmsBean;
import cn.acheng1314.sms.enums.SMSTypeCodeEnum;
import cn.acheng1314.sms.utils.RandomCodeUtil;
import cn.acheng1314.sms.utils.SubMailUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 短信验证码服务
 */
@Service
@Slf4j
public class PushSmsWrapServiceImpl implements IPushSmsWrapService {
    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private SubMailConfig subMailConfig;

    /**
     * 发送短信验证码
     *
     * @param smsCodeDTO
     * @return
     */
    @Override
    public ResponseWrap<Boolean> sendCode(SmsCodeDTO smsCodeDTO) {

        String countryCode = smsCodeDTO.getCountryCode();
        String phone = smsCodeDTO.getPhone();
        String code = RandomCodeUtil.createRandomNum(6);

        SubMailInterSmsBean resultBean = null;
        String content = null;
        if (PushConstants.CHINA_COUNTRY_CODE.equals("+" + countryCode)) {
            //国内短信
            content = "【YJ_Smart】您的验证码"+ code +"，该验证码5分钟内有效，请勿泄漏于他人！";
            resultBean = SubMailUtil.sendChinaSms(subMailConfig.getChinaSmsHost(), subMailConfig.getChinaAppId(), phone, content, subMailConfig.getChinaAppKey());
        }else {
            //国际短信
            content = "【YJ_Smart】Your verification code : "+ code +". The verification code is valid within 5 minutes, do not tell to others!";
            phone = "+" + countryCode + phone;
            resultBean = SubMailUtil.sendInternationalSms(subMailConfig.getInternalSmsHost(), subMailConfig.getInternalAppId(), phone, content, subMailConfig.getInternalAppKey());
        }
        if (resultBean.isOk()) {
            String key = getKey(smsCodeDTO);
            redisUtil.set(key, code, 5, TimeUnit.MINUTES);
            return ResponseWrap.<Boolean>instance().wrap(Boolean.TRUE, "验证码发送成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.INTERNAL_SERVER_ERROR, "验证码发送失败");
    }

    @Override
    public ResponseWrap<String> getCode(SmsCodeDTO smsCodeDTO) {
        String key = getKey(smsCodeDTO);
        String code = (String) redisUtil.get(key);
        return ResponseWrap.<String>instance().wrap(code,"验证码获取成功");
    }

    private String getKey(SmsCodeDTO smsCodeDTO){
        String key = RedisKeyFormatUtil.generateSmsKey(PushConstants.serviceName, smsCodeDTO.getPhone());
        SMSTypeCodeEnum smsTypeCodeEnum = SMSTypeCodeEnum.getSMSTypeCodeEnum(smsCodeDTO.getSmsType());
        if (smsTypeCodeEnum != null){
            key = RedisKeyFormatUtil.generateSmsKey(PushConstants.serviceName, smsCodeDTO.getPhone(), smsTypeCodeEnum.getCode());
        }
        return key;
    }
}
