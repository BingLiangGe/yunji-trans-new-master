package cn.acheng1314.trans.enums;

import lombok.Getter;

/**
 * 登录平台枚举
 */
@Getter
public enum LoginPlatformEnum {

    /**
     * 设备登录
     */
    device("device"),
    /**
     * pd登录
     */
    win("pc"),
    mac("pc"),
    linux("pc"),

    web("h5"),

    /**
     * 手机登录
     */
    android("mobile"),
    ios("mobile");

    @Getter
    private final String type;

    LoginPlatformEnum(String type) {
        this.type = type;
    }

}
