package cn.acheng1314.trans.entity;

import lombok.Data;

import java.io.Serializable;

/**
 * @Title: 语种默认支持渠道表映射
 * @Author: X-TAN
 * @Date: 2020/4/13 15:00
 */
@Data
public class TransDefault implements Serializable {

    /**
     * id
     */
    private Integer id;

    /**
     * 渠道Id
     */
    private Integer channelId;
}
