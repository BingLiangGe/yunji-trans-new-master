package cn.acheng1314.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("t_device_ic_change_log")
public class DeviceIcChangeLog extends Model<DeviceIcChangeLog> implements Serializable {

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 用户id
     */
    @TableField("user_id")
    private String userId;

    /**
     * 手机号
     */
    @TableField("phone")
    private String phone;

    /**
     * 用户名
     */
    @TableField("username")
    private String username;

    /**
     * ble
     */
    @TableField("ble")
    private String ble;

    /**
     * 原ic
     */
    @TableField("old_ic")
    private String oldIc;

    /**
     * 新ic
     */
    @TableField("new_ic")
    private String newIc;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 操作人id
     */
    @TableField("creator_id")
    private Long creatorId;

    /**
     * 操作人名称
     */
    @TableField("creator_name")
    private String creatorName;

    /**
     * 操作人账号
     */
    @TableField("creator_account")
    private String creatorAccount;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private LocalDateTime updateTime;

}
