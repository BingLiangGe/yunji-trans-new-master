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
@TableName("t_cloud_manager_match_log")
public class CloudManagerMatchLog extends Model<CloudManagerMatchLog> implements Serializable {

    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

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
     * 用户id
     */
    @TableField("user_id")
    private String userId;

    /**
     * ble地址
     */
    @TableField("ble")
    private String ble;

    /**
     * ic地址
     */
    @TableField("ic")
    private String ic;

    /**
     * ios识别设备专用字段
     */
    @TableField("bt")
    private String bt;

    /**
     * 设备别名
     */
    @TableField("device_nick_name")
    private String deviceNickName;

    /**
     * 设备类型名称
     */
    @TableField("device_type_name")
    private String deviceTypeName;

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
