package cn.acheng1314.trans.components;

import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "yunji")
@Getter
@Setter
public class YunjiProperty {

    @Value("10")
    private Long keepAliveTime;

    @Value("20")
    private Integer corePoolSize;

    @Value("30")
    private Integer maximumPoolSize;

    @Value("ws://rtrans.yunjivip.cn/ats/")
    private String wsUrl;

    @Value("http://rtrans.yunjivip.cn/api/auth")
    private String authUrl;
    @Value("11a5734f74aeaeb0c9")
    private String appId;

    @Value("9f0c146dc972ac6863139a7baf80929d")
    private String secretKey;

}
