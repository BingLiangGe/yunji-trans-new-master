package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_trans_vip_config_temporary")
public class TransVipConfigTemporary {

    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("vip_id")
    private Integer vipId;

    @TableField("region_id")
    private Integer regionId;

    @TableField("device_type_ids")
    private String deviceTypeIds;

    @TableField("service_code")
    private String serviceCode;

    @TableField("status")
    private Integer status;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
