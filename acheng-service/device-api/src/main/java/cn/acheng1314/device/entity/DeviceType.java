package cn.acheng1314.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 设备类型
 */
@Data
@TableName("t_device_type")
public class DeviceType extends Model<DeviceType> {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 设别类型名称
     */
    @TableField(value = "name")
    private String name;

    @TableField(value = "img_url")
    private String imgUrl;

    @TableField(value = "code")
    private String code;

    /**
     * 设别类型详细说明
     */
    @TableField(value = "remark")
    private String remark;

    /**
     * 是否加密
     */
    @TableField(value = "is_encrypt")
    private Boolean isEncrypt;

    /**
     * 是否需要解绑 默认true
     */
    @TableField(value = "need_unbind")
    private Boolean needBind;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private LocalDateTime updateTime;

    /**
     * 该机型是否需要通过测试环境才允许生产使用
     */
    @TableField(value = "is_test")
    private Boolean isTest;

    /**
     * 是否系统自动激活
     */
    @TableField(value = "is_auto_active")
    private Boolean isAutoActive;
}
