package com.yunji.enums;

import lombok.Getter;

/**
 * @ClassName AuthCodeEnum
 * @Description 短信验证码信息
 * @Author qinghua
 * @Date 2018/11/12 0:45
 * @Version 1.0
 **/
@Getter
public enum AuthCodeEnum {
    ERROR(1, "短信验证码过期或不正确"),
    SUCCESS(2, "短信验证码验证成功"),
    DISABLED(3, "短信验证码已失效,请重新获取"),
    ;
    private Integer code;

    private String message;

    AuthCodeEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
