package cn.acheng1314.trans.translation.common.model.params;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * @Title: 谷歌渠道参数类
 * @Author: X-TAN
 * @Date: 2020/4/8 12:00
 */

@Getter
@Setter
public class GoogleParams extends ChannelParams implements Serializable {

    /**
     * 地址
     */
    private String host;

    /**
     * 秘钥
     */
    private String key;

    @Override
    public String getTokenKey() {
        return null;
    }
}


