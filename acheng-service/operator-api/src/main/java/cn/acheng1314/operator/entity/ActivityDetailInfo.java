package cn.acheng1314.operator.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 活动详细信息表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName(value = "t_activity_detail_info")
public class ActivityDetailInfo extends Model<ActivityDetailInfo> {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 活动名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 过期时间类型
     * LONG_TERM：长期
     * SPECIFY_TIME：指定时间
     *
     * @see cn.acheng1314.operator.constant.ExpireTypeEnum
     */
    @TableField(value = "expire_type")
    private String expireType;

    /**
     * 过期时间字符串（只针对指定时间（2020.05.07-2020.08-07））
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
     * 设备是否激活状态（0：否，1：是）
     */
    @TableField(value = "device_is_activate")
    private Boolean deviceIsActivate;

    /**
     * 渠道id
     */
    @TableField(value = "region_id")
    private Integer regionId;

    /**
     * 活动介质（设备资源：RESOURCES，优惠劵：COUPON）
     *
     * @see cn.acheng1314.operator.constant.ActivityTypeEnum
     */
    @TableField(value = "activity_type")
    private String activityType;

    /**
     * 活动状态（1：可用，0：禁用）
     */
    @TableField(value = "status")
    private Boolean status;

    /**
     * 是否过期（1：是，0：否）
     * 针对未激活设备--激活赠送
     */
    @TableField(value = "is_expire")
    private Boolean isExpire;

    /**
     * 活动描述
     */
    @TableField(value = "remark")
    private String remark;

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
