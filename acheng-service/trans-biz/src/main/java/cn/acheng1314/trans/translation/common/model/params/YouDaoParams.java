package cn.acheng1314.trans.translation.common.model.params;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * @Title: 有道渠道参数类
 * @Author: X-TAN
 * @Date: 2020/4/8 12:00
 */
@Getter
@Setter
public class YouDaoParams extends ChannelParams implements Serializable {
    private String host;

    private String appKey;

    private String subscriptionKey;

    @Override
    public String getTokenKey() {
        return null;
    }
}
