package cn.acheng1314.sms.service.impl;


import cn.acheng1314.sms.config.AliyunSmsProperty;
import cn.acheng1314.sms.dto.AliSmsDTO;
import cn.acheng1314.sms.dto.SmsDTO;
import cn.acheng1314.sms.enums.SMSTemplateEnum;
import cn.acheng1314.sms.service.SmsService;
import cn.acheng1314.sms.utils.AliyunSmsUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 阿里短信服务实现
 */
@Service("aliSmsService")
@Slf4j
public class AliSmsServiceImpl implements SmsService {
    @Autowired
    private AliyunSmsProperty aliyunSmsProperty;

    @Override
    public String sendCodeMsg(SmsDTO dto, AliyunSmsProperty aliyunSmsProperty) {
        AliSmsDTO aliSmsDTO = new AliSmsDTO();
        aliSmsDTO.setBodySign(dto.getCodeSign());
        aliSmsDTO.setMobile(dto.getMobile());
        aliSmsDTO.setTemplate(SMSTemplateEnum.COMMON_TEMPLATE.getTemplate());
        SMSTemplateEnum templateEnum = SMSTemplateEnum.getSmsTemplateEnum(dto.getSmsType());
        if (templateEnum != null) {
            switch (templateEnum) {
                case LOGIN:
                    aliSmsDTO.setTemplate(SMSTemplateEnum.LOGIN.getTemplate());
                    break;
                case REGISTER:
                    aliSmsDTO.setTemplate(SMSTemplateEnum.REGISTER.getTemplate());
                    break;
                case CHANGE_PASSWORD:
                    aliSmsDTO.setTemplate(SMSTemplateEnum.CHANGE_PASSWORD.getTemplate());
                    break;
                case BIND_PHONE:
                    aliSmsDTO.setTemplate(SMSTemplateEnum.BIND_PHONE.getTemplate());
                    break;
                case COMMON_TEMPLATE:
                    aliSmsDTO.setTemplate(SMSTemplateEnum.COMMON_TEMPLATE.getTemplate());
                    break;
                default:
                    aliSmsDTO.setTemplate(SMSTemplateEnum.COMMON_TEMPLATE.getTemplate());
                    break;
            }
        }
        return AliyunSmsUtil.sendCode(aliSmsDTO, aliyunSmsProperty);
    }

}
