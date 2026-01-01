package cn.acheng1314.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
@TableName("t_cloud_manager_device_match")
public class CloudManagerDeviceMatch extends Model<CloudManagerDeviceMatch> {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("manager_user_id")
    private String managerUserId;

    @TableField("manager_user_account")
    private String managerUserAccount;

    @TableField("device_tag")
    private String deviceTag;

    @TableField("device_name")
    private String deviceName;

    //是否默认 0:否 1:是
    @TableField("default_status")
    private Boolean defaultStatus;

    //蓝牙耳机mac地址
    @TableField("mac_bluetooth")
    private String macBluetooth;

    //蓝牙耳机ble地址
    @TableField("mac_ble")
    private String macBle;

    //ios识别设备专用字段
    @TableField("bt")
    private String bt;

    //ic
    @TableField("ic")
    private String ic;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
