package cn.acheng1314.sms.config;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 赛邮短信的配置信息
 */
@ConfigurationProperties("submail")
@Component
@Slf4j
@Data
public class SubMailConfig {

    @Value("https://api.mysubmail.com/internationalsms/send.json")
    private String internalSmsHost;
    @Value("https://api.mysubmail.com/message/send.json")
    private String chinaSmsHost;

    @Value("61262")
    private String internalAppId;

    @Value("f2955f04bbf314cdc7d8af66dd9a26f7")
    private String internalAppKey;

    @Value("47851")
    private String chinaAppId;

    @Value("5e556d657f209830096577ccd417b3ad")
    private String chinaAppKey;

}
