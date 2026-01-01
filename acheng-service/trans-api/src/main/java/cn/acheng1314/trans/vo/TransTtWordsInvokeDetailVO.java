package cn.acheng1314.trans.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/13 19:22
 */
@Data
public class TransTtWordsInvokeDetailVO implements Serializable {

    /**
     * 翻译通道
     */
    private String channelName;

    /**
     * 状态 false-翻译通道录入术语失败，true-翻译通道录入术语成功
     */
    private Boolean status;

    /**
     * 翻译通道录入术语失败返回消息
     */
    private String msg;

}
