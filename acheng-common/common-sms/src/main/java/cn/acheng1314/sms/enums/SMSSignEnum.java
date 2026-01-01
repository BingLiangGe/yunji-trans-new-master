package cn.acheng1314.sms.enums;

import lombok.Getter;

/**
 * 签名内容
 */
@Getter
public enum SMSSignEnum {

    /**
     * 签名内容
     */
    SIGN_BODY1(1, "云集智能"),
    SIGN_BODY2(2, "云集乐聊"),
    SIGN_BODY3(3, "云管家");

    private Integer code;

    private String message;

    SMSSignEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public static SMSSignEnum getSMSSignEnum(Integer code) {
        for (SMSSignEnum smsSignEnum : SMSSignEnum.values()) {
            if (smsSignEnum.code.equals(code)) {

                return smsSignEnum;
            }
        }
        return SIGN_BODY1;
    }
}
