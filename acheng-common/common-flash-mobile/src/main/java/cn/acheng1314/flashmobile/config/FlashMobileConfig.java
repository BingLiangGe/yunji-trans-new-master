package cn.acheng1314.flashmobile.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties("flash.mobile")
public class FlashMobileConfig {

    @Value("nzRBoEH7")
    private String appKey;

    @Value("OhS5sFSk")
    private String appId;

    @Value("https://api.253.com/open/flashsdk/mobile-query")
    private String flashLoginUrl;
}
