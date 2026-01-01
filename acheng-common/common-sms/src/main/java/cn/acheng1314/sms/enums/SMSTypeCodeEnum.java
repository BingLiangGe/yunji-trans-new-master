package cn.acheng1314.sms.enums;

import lombok.Getter;

public enum SMSTypeCodeEnum {

    DEFAULT(0, "default"),
    REGISTER(1, "register"),
    LOGIN(2, "login"),
    UPDATE_PASSWORD(3, "updatePassword"),
    RESET_PASSWORD(5, "resetPassword"),
    MODIFY_MOBILE(4, "modifyMobile");

    @Getter
    private Integer key;

    private String code;

    SMSTypeCodeEnum(Integer key, String code) {
        this.key = key;
        this.code = code;
    }

    public static SMSTypeCodeEnum getSMSTypeCodeEnum(Integer key) {
        for (SMSTypeCodeEnum smsTypeCodeEnum : SMSTypeCodeEnum.values()) {
            if (smsTypeCodeEnum.key.equals(key)) {
                return smsTypeCodeEnum;
            }
        }
        return null;
    }

    public Integer getKey() {
        return key;
    }

    public void setKey(Integer key) {
        this.key = key;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }
}
