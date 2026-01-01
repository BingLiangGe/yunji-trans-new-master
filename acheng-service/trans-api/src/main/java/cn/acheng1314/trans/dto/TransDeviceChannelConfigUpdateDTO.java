package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class TransDeviceChannelConfigUpdateDTO implements Serializable {

    /**
     * 设备编号
     */
    @NotBlank(message = "deviceTag不能为空")
    private String deviceTag;

    @NotNull(message = "通道id不能为空")
    private Integer channelId;

    /**
     * 屏幕宽度
     */
    @NotNull(message = "screenWidth不能为空")
    private Integer screenWidth;

    /**
     * 屏幕高度
     */
    @NotNull(message = "screenHeight不能为空")
    private Integer screenHeight;

    /**
     * app名称
     */
    @NotBlank(message = "appName不能为空")
    private String appName;

    /**
     * app包名
     */
    @NotBlank(message = "appPackage不能为空")
    private String appPackage;

    /**
     * app版本号
     */
    @NotBlank(message = "appVersion不能为空")
    private String appVersion;

    /**
     * 安卓系统编号
     */
    @NotBlank(message = "androidId不能为空")
    private String androidId;

    /**
     * 机器安卓系统api版本号
     */
    @NotNull(message = "androidApiVersion不能为空")
    private Integer androidApiVersion;
}
