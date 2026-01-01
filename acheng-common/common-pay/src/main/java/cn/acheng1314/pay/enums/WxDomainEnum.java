package cn.acheng1314.pay.enums;

/**
 * <p>微信支付可用域名枚举</p>
 */
public enum WxDomainEnum {
    /**
     * 中国国内
     */
    CHINA("https://api.mch.weixin.qq.com"),
    /**
     * 中国国内(备用域名)
     */
    CHINA2("https://api2.mch.weixin.qq.com"),
    /**
     * 东南亚
     */
    HK("https://apihk.mch.weixin.qq.com"),
    /**
     * 其它
     */
    US("https://apius.mch.weixin.qq.com");


    /**
     * 域名
     */
    private final String domain;

    WxDomainEnum(String domain) {
        this.domain = domain;
    }

    public String getType() {
        return domain;
    }
}
