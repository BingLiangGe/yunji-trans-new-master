package cn.acheng1314.device.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author snh
 * @description: TODO
 * @date 2022/3/29
 */
@Data
@Component
@ConfigurationProperties(prefix = "screen")
public class ScreenH5Config {

    private String url;

}
