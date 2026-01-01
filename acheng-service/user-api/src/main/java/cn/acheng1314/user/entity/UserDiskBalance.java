package cn.acheng1314.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_user_disk_balance")
public class UserDiskBalance extends Model<UserDiskBalance> {

    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("user_id")
    private String userId;

    @TableField("region_id")
    private Integer regionId;

    @TableField("total_size")
    private BigDecimal totalSize;

    @TableField("available_size")
    private BigDecimal availableSize;

    @TableField("used_size")
    private BigDecimal usedSize;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
