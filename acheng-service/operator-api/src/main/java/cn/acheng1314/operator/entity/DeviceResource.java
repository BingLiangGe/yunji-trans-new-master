package cn.acheng1314.operator.entity;

import cn.acheng1314.operator.constant.DeviceResourcesEnum;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 设备资源信息表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName(value = "t_activity_device_resource")
public class DeviceResource extends Model<DeviceResource> {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 活动id
     */
    @TableField(value = "activity_id")
    private Long activityId;

    /**
     * 资源类型
     * VOICE("VOICE", "语音包"),
     * LOCAL("LOCAL", "归属地网盘"),
     * INTER("INTER", "国际网盘");
     *
     * @see DeviceResourcesEnum
     */
    @TableField(value = "resources_type")
    private String resourcesType;

    /**
     * 时长（秒），容量（G）
     */
    @TableField(value = "size")
    private Integer size;

    /**
     * 过期时间类型
     * LONG_TERM：长期
     * SPECIFY_TIME：指定时间
     * EXPIRE_DATE：获取后有效天数
     *
     * @see cn.acheng1314.operator.constant.ExpireTypeEnum
     */
    @TableField(value = "expire_type")
    private String expireType;

    /**
     * 过期时间字符串（长期为空，天数/指定时间（2020.05.07-2020.08-07））
     */
    @TableField(value = "expire_time_str")
    private String expireTimeStr;

    /**
     * 开始时间（只针对指定时间）
     */
    @TableField(value = "begin_time")
    private LocalDateTime beginTime;

    /**
     * 结束时间（只针对指定时间）
     */
    @TableField(value = "end_time")
    private LocalDateTime endTime;

    /**
     * 是否过期（1：是，0：否）
     */
    @TableField(value = "is_expire")
    private Boolean isExpire;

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
