package cn.acheng1314.device.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@Data
@ConfigurationProperties(prefix = "netease")
public class NetEaseConfig {

    private String imAppkey;
    private String imAppSecret;
    private String imCreateActionUrl;
    private String imRefreshTokenUrl;

}
