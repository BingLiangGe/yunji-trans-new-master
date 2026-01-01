package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = false)
@Data
@TableName("t_trans_vip_config")
public class TransVipConfig extends Model<TransVipConfig> {

    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("vip_id")
    private Integer vipId;

    @TableField("service_codes")
    private String serviceCodes;

    @TableField("region_id")
    private Integer regionId;

    @TableField("device_type_ids")
    private String deviceTypeIds;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
