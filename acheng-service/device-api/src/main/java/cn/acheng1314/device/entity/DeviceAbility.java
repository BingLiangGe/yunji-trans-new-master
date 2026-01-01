package cn.acheng1314.device.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 设备能力
 */
@Data
@TableName("t_device_ability")
public class DeviceAbility implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 服务名称
     */
    @TableField(value = "ability_name")
    private String abilityName;

    /**
     * 服务描述
     */
    @TableField(value = "remark")
    private String remark;

    /**
     * url
     */
    @TableField(value = "url")
    private String url;


    /**
     * 排序
     */
    @TableField(value = "sort")
    private Integer sort;

    /**
     * 能力可用状态 0-可用 1-不可用
     */
    @TableField(value = "state")
    private Integer state;

}
