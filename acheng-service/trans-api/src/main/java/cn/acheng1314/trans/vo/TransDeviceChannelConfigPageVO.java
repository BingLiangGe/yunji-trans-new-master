package cn.acheng1314.trans.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class TransDeviceChannelConfigPageVO implements Serializable {

    /**
     * 设备编号
     */
    private String deviceTag;

    /**
     * 通道编号
     */
    private Integer channelId;

    /**
     * 通道名称
     */
    private String channelName;

    /**
     * 屏幕宽度
     */
    private Integer screenWidth;

    /**
     * 屏幕高度
     */
    private Integer screenHeight;

    /**
     * app名称
     */
    private String appName;

    /**
     * app包名
     */
    private String appPackage;

    /**
     * app版本号
     */
    private String appVersion;

    /**
     * 安卓系统编号
     */
    private String androidId;

    /**
     * 机器安卓系统api版本号
     */
    private Integer androidApiVersion;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    private LocalDateTime updateTime;
}
