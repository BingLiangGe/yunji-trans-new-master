package cn.acheng1314.pay.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 微信配置数据
 */
@Component
@ConfigurationProperties(prefix = "wxpay")
@Data
public class WxPayConfig {
    /**
     * 微信appId
     */
    private String appId;

    /**
     * 商户id
     */
    private String mchId;

    /**
     * 商户加密密钥
     */
    private String payMchKey;

    /**
     * 异步通知地址
     */
    private String notifyUrl;

    /**
     * 微信统一下单地址
     * https://api.mch.weixin.qq.com/pay/unifiedorder
     */
    private String unifiedOrderUrl;


}
