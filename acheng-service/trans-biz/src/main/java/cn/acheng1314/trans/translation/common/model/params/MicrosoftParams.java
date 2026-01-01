package cn.acheng1314.trans.translation.common.model.params;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * @Title: 微软渠道参数类
 * @Author: X-TAN
 * @Date: 2020/4/8 12:00
 */

@Getter
@Setter
public class MicrosoftParams extends ChannelParams implements Serializable {

    private String host;

    private String authHost;

    private String appKey;

    private String subscriptionKey;

    private String speechSubscriptionKey;

    private String region;

    private String appId;

    private String clientId;

    @Override
    public String getTokenKey() {
        return this.speechSubscriptionKey;
    }
}
