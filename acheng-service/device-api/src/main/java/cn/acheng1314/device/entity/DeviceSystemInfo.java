package cn.acheng1314.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_device_system_info")
public class DeviceSystemInfo extends Model<DeviceSystemInfo> {

    @TableId(type = IdType.AUTO)
    private Integer id;

    //设备号
    @TableField("device_tag")
    private String deviceTag;

    //设备id
    @TableField("device_id")
    private Long deviceId;

    //设备类型id
    @TableField("device_type_id")
    private Integer deviceTypeId;

    //sn号
    @TableField("sn")
    private String sn;

    //mac地址
    @TableField("mac")
    private String mac;

    //固件号
    @TableField("os")
    private String os;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

    //设备名称
    @TableField("device_name")
    private String deviceName;

    //设备电量
    @TableField("battery")
    private String battery;

    //连接方式
    @TableField("link_mode")
    private String linkMode;

}
