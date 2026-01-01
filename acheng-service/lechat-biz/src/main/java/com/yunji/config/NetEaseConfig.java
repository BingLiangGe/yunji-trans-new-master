package com.yunji.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

@Component
@Data
@ConfigurationProperties(prefix = "netease")
public class NetEaseConfig {

    private String imAppkey;
    private String imAppSecret;

}
