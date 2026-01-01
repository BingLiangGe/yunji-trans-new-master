package cn.acheng1314.trans.translation.common.model.params;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * @Title: AleFen渠道参数类
 * @Author: X-TAN
 * @Date: 2020/4/8 12:00
 */
@Getter
@Setter
public class AleFenParams extends ChannelParams implements Serializable {

    private String host;

    private String userName;

    private String password;

    /**
     * 获取token的key
     *
     * @param aleFenParams
     * @return
     */
    public String getTokenKey() {
        return this.getUserName() + this.getPassword();
    }


}
