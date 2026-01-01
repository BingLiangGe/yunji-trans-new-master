package cn.acheng1314.system.config;


import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.io.Serializable;

/**
 * system 一些配置
 */
@Configuration
@Data
@ConfigurationProperties("system")
public class SystemConfig implements Serializable {

    /**
     * 密码盐
     */
    @Value("b934d55bd7120e5d")
    private String salt;

}
