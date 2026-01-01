package cn.acheng1314.operator.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties("share")
public class ShareTemplate {

    private String desc;

    private String url;
}
