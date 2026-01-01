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
public enum UserEnum {
    REG_ERROR(20001, "用户注册失败"),
    REG_SUCCESS(20002, "用户注册成功"),
    LOGIN_ERROR(20003, "账号或密码错误"),
    TOKEN_IS_NULL(20004, "token为空"),
    REG_EXISTS_ERROR(2005, "已注册"),
    USER_NOT_EXISTS(2006, "用户不存在"),
    ID_IS_NULL(2007, "id不能为空"),
    ;
    private Integer code;

    private String message;

    UserEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
