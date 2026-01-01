package cn.acheng1314.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("t_user_disk_detail")
public class UserDiskDetail extends Model<UserDiskDetail> {

    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    @TableField("user_id")
    private String userId;

    @TableField("region_id")
    private Integer regionId;

    @TableField("file_id")
    private String fileId;

    @TableField("use_size")
    private BigDecimal useSize;

    @TableField("business_type")
    private String businessType;

    @TableField("del_status")
    private Boolean delStatus;

    //操作类型 0:扣除 1:添加
    @TableField("operation_type")
    private Integer operationType;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;

}
