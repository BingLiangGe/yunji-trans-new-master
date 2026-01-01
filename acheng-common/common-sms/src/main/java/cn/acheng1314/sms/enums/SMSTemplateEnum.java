package cn.acheng1314.sms.enums;

import lombok.Getter;

/**
 * 阿里消息模板
 */
@Getter
public enum SMSTemplateEnum {

    /**
     * 消息模板
     */
    REGISTER(0, "SMS_171051647", "注册"),

    LOGIN(1, "SMS_175985456", "登录"),

    BIND_PHONE(2, "SMS_176000468", "绑定手机"),

    CHANGE_PASSWORD(3, "SMS_176090056", "密码修改"),

    COMMON_TEMPLATE(4, "SMS_171106615", "公共通用消息");


    private Integer code;

    private String template;

    private String description;

    SMSTemplateEnum(Integer code, String template, String description) {
        this.code = code;
        this.template = template;
        this.description = description;
    }

    public static SMSTemplateEnum getSmsTemplateEnum(Integer code) {
        for (SMSTemplateEnum templateEnum : SMSTemplateEnum.values()) {
            if (templateEnum.code.equals(code)) {
                return templateEnum;
            }
        }
        return null;
    }
}
