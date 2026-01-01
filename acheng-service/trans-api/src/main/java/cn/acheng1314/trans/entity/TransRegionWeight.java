package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 权重
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "t_trans_region_weight")
public class TransRegionWeight extends Model<TransRegionWeight> implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField(value = "region_name")
    private String regionName;
    @TableField(value = "region_code")
    private String regionCode;
    @TableField(value = "trans_type")
    private String transType;
    @TableField(value = "tflag")
    private Long tflag;
    @TableField(value = "weight")
    private Integer weight;
    @TableField(value = "create_time")
    private LocalDateTime createTime;
    @TableField(value = "update_time")
    private LocalDateTime updateTime;

}
