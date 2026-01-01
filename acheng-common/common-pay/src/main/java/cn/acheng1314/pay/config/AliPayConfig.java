package cn.acheng1314.pay.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 支付宝支付参数
 */
@Component
@ConfigurationProperties(prefix = "alipay")
@Data
public class AliPayConfig {

    /**
     * url
     * https://openapi.alipay.com/gateway.do
     */
    private String serviceUrl;
    /**
     * appid
     */
    private String appId;
    /**
     * pid
     */
    private String pid;
    /**
     * 支付宝公钥
     */
    private String publicKey;
    /**
     * 私钥
     */
    private String privateKey;

    /**
     * 回调地址
     */
    private String notifyUrl;

}
