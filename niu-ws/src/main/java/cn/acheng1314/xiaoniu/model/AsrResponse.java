package cn.acheng1314.xiaoniu.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class AsrResponse implements Serializable {

    /**
     * 请求的唯一标识
     */
    private String seq;

    /**
     * 请求的接口类型
     */
    private String action;

    /**
     * 返回的数据
     */
    private String data;

    /**
     * 是否动态修正最终结果 true-是最终结果，false-非最终结果
     */
    private Boolean dc;

    /**
     * 与网优的连接状态 TRUE-正常，FALSE-断开连接
     */
    private Boolean status = Boolean.TRUE;

}
