package cn.acheng1314.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@TableName("t_device_match")
public class DeviceMatch extends Model<DeviceMatch> {

    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("device_id_master")
    private String deviceIdMaster;

    @TableField("master_random")
    private String masterRandom;

    @TableField("device_id_slave")
    private String deviceIdSlave;

    @TableField("slave_random")
    private String slaveRandom;

    @TableField("screen_random")
    private String screenRandom;

    @TableField("create_time")
    private Date createTime;

    @TableField("update_time")
    private Date updateTime;
}