package cn.acheng1314.app.enums;

import cn.acheng1314.app.constants.AppConstants;
import lombok.Getter;

@Getter
public enum SecurityCodeEnum {

    //短信验证码类型//1注册、2登录、3、修改密码、4、更换手机号 5 重置密码
    MODIFY_MOBILE(4, AppConstants.USER_SECURITY_CODE_MOBILE_PREFIX),
    MODIFY_PASSWORD(5, AppConstants.USER_SECURITY_CODE_PASSWORD_PREFIX);


    private final Integer key;

    private final String redisKey;

    SecurityCodeEnum(Integer key, String redisKey) {
        this.key = key;
        this.redisKey = redisKey;
    }

    public static SecurityCodeEnum getByKey(Integer key) {
        for (SecurityCodeEnum securityCodeEnum : SecurityCodeEnum.values()) {
            if (securityCodeEnum.key.equals(key)) {
                return securityCodeEnum;
            }
        }
        return null;
    }
}
