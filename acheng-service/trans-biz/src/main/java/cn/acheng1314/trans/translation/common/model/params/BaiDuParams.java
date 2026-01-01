package cn.acheng1314.trans.translation.common.model.params;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * @Title: 百度渠道参数类
 * @Author: X-TAN
 * @Date: 2020/4/8 12:00
 */
@Getter
@Setter
public class BaiDuParams extends ChannelParams implements Serializable {

    private String host;

    private String authHost;

    private String appId;

    private String securityKey;

    private String apiKey;

    @Override
    public String getTokenKey() {
        return this.apiKey + this.securityKey;
    }

}
