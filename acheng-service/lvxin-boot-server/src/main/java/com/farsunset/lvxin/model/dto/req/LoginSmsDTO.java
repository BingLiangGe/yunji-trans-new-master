package com.farsunset.lvxin.model.dto.req;

import java.io.Serializable;

/**
 * 短信验证码登录请求参数
 */
public class LoginSmsDTO implements Serializable {

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 验证码
     */
    private String smsCode;

    private String countryCode;

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getSmsCode() {
        return smsCode;
    }

    public void setSmsCode(String smsCode) {
        this.smsCode = smsCode;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
    }
}
