package cn.acheng1314.trans.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 日志
 */
@Data
public class TransLogDTO implements Serializable {

    /**
     * 主键
     */
    private String id;

    /**
     * 设备id
     */
    private String deviceId;
    /**
     * ip
     */
    private String ip;
    /**
     * 源语言id
     */
    private Long fromId;
    /**
     * 目标语言
     */
    private Long toId;
    /**
     * 内容
     */
    private String content;
    /**
     * 结果
     */
    private String result;
    /**
     * 区域
     */
    private String region;
    /**
     * 耗时
     */
    private Long time;
    /**
     * 翻译渠道
     */
    private Long channelId;
    /**
     * 备注
     */
    private String remark;

    /**
     * 翻译记录时间戳唯一标识
     */
    private String seq;

}
