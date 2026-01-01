package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("t_trans_device_config")
@EqualsAndHashCode(callSuper = true)
public class TransDeviceConfig extends Model<TransDeviceConfig> implements Serializable {

    /**
     * 设备编号
     */
    @TableId(value = "device_tag", type = IdType.INPUT)
    private String deviceTag;

    /**
     * 屏幕宽度
     */
    @TableField(value = "screen_width")
    private Integer screenWidth;

    /**
     * 屏幕高度
     */
    @TableField(value = "screen_height")
    private Integer screenHeight;

    /**
     * app名称
     */
    @TableField(value = "app_name")
    private String appName;

    /**
     * app包名
     */
    @TableField(value = "app_package")
    private String appPackage;

    /**
     * app版本号
     */
    @TableField(value = "app_version")
    private String appVersion;

    @TableField(value = "imei")
    private String imei;

    /**
     * 安卓系统编号
     */
    @TableField(value = "android_id")
    private String androidId;

    /**
     * 机器安卓系统api版本号
     */
    @TableField(value = "android_api_version")
    private Integer androidApiVersion;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    @TableField(value = "update_time")
    private LocalDateTime updateTime;
}
