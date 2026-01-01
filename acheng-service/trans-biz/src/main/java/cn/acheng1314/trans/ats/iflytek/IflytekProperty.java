package cn.acheng1314.trans.ats.iflytek;

import lombok.Data;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/7/16 18:28
 */
@Data
@Component
@ConfigurationProperties(prefix = "iflytek")
public class IflytekProperty {

    @Value("ws://ws-api.xfyun.cn")
    private String asrUrl;

    @Value("5b0a73df")
    private String appId;

    @Value("18fe280605ff98e99939cab9b4586279")
    private String asrApiKey;

    @Value("6854cf115c1b5e0975085dc0ebafa07d")
    private String asrApiSecretKey;

    @Value("ws://xfasrws.yunjivip.cn/v1/ws")
    private String realTimeUrl;

    @Value("d1738a0460b4eb09ba795f84bff98c74")
    private String realTimeApiKey;

}