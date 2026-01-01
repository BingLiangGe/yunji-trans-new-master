package cn.acheng1314.user.enums;

public enum RegisterTypeEnum {

    //密码登陆
    PASSWORD("password"),
    //验证码登陆
    CODE("code"),
    //微信登陆
    WE_CHAT("weixin"),
    //捷验一键登录
    JVERIFY("jverify");

    private String type;

    RegisterTypeEnum(String type) {
        this.type = type;
    }
}
