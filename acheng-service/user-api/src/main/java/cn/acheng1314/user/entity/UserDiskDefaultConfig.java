package cn.acheng1314.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_user_disk_default_config")
public class UserDiskDefaultConfig extends Model<UserDiskDefaultConfig> {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("region_id")
    private Integer regionId;

    @TableField("default_size")
    private BigDecimal defaultSize;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
