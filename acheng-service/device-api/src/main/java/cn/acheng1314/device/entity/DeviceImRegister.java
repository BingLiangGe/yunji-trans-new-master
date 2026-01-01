package cn.acheng1314.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_device_im_register")
public class DeviceImRegister {

    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("device_id")
    private String deviceId;

    @TableField("acc_id")
    private String accId;

    @TableField("token")
    private String token;

    @TableField("create_time")
    private LocalDateTime createTime;

}