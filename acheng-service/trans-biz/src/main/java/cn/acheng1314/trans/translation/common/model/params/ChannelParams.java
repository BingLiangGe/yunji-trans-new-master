package cn.acheng1314.trans.translation.common.model.params;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * @Title: 渠道参数配置类的通用父类
 * @Author: X-TAN
 * @Date: 2020/4/3 15:50
 */
@Getter
@Setter
public abstract class ChannelParams implements Serializable {

    /**
     * redisHashKey/数据库t_trans_property主键，使用时便于标识使用的是那一份配置参数
     */
    private Integer id;

    public abstract String getTokenKey();

}
