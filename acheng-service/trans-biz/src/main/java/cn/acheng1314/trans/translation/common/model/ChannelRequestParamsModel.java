package cn.acheng1314.trans.translation.common.model;

import cn.acheng1314.trans.translation.common.model.params.ChannelParams;

import java.io.Serializable;

/**
 * @Title: 接口渠道参数包装类
 * @Author: X-TAN
 * @Date: 2020/4/9 17:17
 */
public class ChannelRequestParamsModel implements Serializable {

    private ChannelParams params;

    public static ChannelRequestParamsModel create() {
        return new ChannelRequestParamsModel();
    }

    public ChannelRequestParamsModel setParams(ChannelParams params) {
        this.params = params;
        return this;
    }

    public ChannelParams getParams() {
        return params;
    }
}
