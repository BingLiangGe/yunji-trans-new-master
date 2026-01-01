package cn.acheng1314.trans.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties("region")
public class DefaultRegion {

    private Integer regionId;

    private String deviceTag;
}
