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
 * 区域
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "t_trans_region")
public class TransRegion extends Model<TransRegion> implements Serializable {

    /**
     * 区域主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 区域名称
     */
    @TableField(value = "region_name")
    private String regionName;
    /**
     * 区域编码
     */
    @TableField(value = "region_code")
    private String regionCode;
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
}
