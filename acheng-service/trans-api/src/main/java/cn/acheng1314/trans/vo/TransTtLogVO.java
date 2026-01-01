package cn.acheng1314.trans.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;


/**
 * 翻译记录vo
 * @author yunji01
 */

@Data
public class TransTtLogVO implements Serializable {

    private String id;

    /**
     * 设备Id
     */
    private String deviceId;
    /**
     * ip
     */
    private String ip;

    /**
     * 源语言
     */
    private String from;


    /**
     * 源语言id
     */
    private Long fromId;

    /**
     * 目标语言
     */
    private String to;

    /**
     * 目标语言id
     */
    private Long toId;

    /**
     * 翻译内容
     */
//    private String content;

    /**
     * 翻译结果
     */
//    private String result;

    /**
     * 翻译渠道ID，翻译源列表的自增ID
     */
    private Long channelId;

    /**
     * 翻译渠道ID
     */
    private String channelName;


    /**
     * 区域
     */
    private String region;

    /**
     * 耗时
     */
    private Long time;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;



}
