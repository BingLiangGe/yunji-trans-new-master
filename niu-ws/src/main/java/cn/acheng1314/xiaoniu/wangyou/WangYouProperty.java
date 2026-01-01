package cn.acheng1314.xiaoniu.wangyou;

import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @Title: 网优配置参数实体
 * @Author: X-TAN
 * @Date: 2020/7/17 17:27
 */
@Component
//@ConfigurationProperties(prefix = "wangyou")
@Getter
@Setter
public class WangYouProperty {
    /**
     * 获取认证token接口请求秘钥
     */
    @Value("xo7yc6x")
    private String appId;

    /**
     * apikey
     */
    @Value("72334b64716a3453ab15965d73c25109")
    private String apiKey;

    /**
     * 连接地址
     */
    @Value("http://47.244.168.160:8700/ws")
    private String url;

    /**
     * token请求地址
     */
    @Value("http://47.244.168.160:8802/requestToken")
    private String tokenHost;

    /**
     * 最大连接数
     */
    @Value("500")
    private Integer poolMaximumSize;

    /**
     * 连接饱和时间（分钟）默认30分钟
     */
    @Value("5")
    private Long keepAlineTime;
}
