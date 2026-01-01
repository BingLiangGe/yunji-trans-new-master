package cn.acheng1314.tranTest.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@ConfigurationProperties(prefix = "trans")
@Configuration
public class TransServerConfig {

    private String wsHost;
    private String deviceTag;
    private String deviceHost;

}
