package cn.acheng1314.trans.translation.common.model.params;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * @Title: 小牛渠道参数类
 * @Author: X-TAN
 * @Date: 2020/4/8 12:00
 */
@Getter
@Setter
public class NiuParams extends ChannelParams implements Serializable {

    private String apiKey;

    private String host;

    @Override
    public String getTokenKey() {
        return null;
    }
}
