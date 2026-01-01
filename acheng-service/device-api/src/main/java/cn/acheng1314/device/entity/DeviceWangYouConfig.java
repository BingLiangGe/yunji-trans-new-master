package cn.acheng1314.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_trans_wangyou_device_config")
public class DeviceWangYouConfig extends Model<DeviceWangYouConfig> {

    @TableId(value = "sn", type = IdType.INPUT)
    private String sn;

    @TableField("imei")
    private String imei;

    @TableField("width")
    private Integer width;

    @TableField("height")
    private Integer height;

    @TableField("app_name")
    private String appName;

    @TableField("app_package")
    private String appPackage;

    @TableField("app_ver")
    private String appVer;

    @TableField("android_id")
    private String androidId;

    @TableField("android")
    private Integer android;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

}
