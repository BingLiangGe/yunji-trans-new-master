package cn.acheng1314.dog.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties("dog")
@Component
@Data
public class DogConfig {

    private String appKey;

    private String privateKey;
}
