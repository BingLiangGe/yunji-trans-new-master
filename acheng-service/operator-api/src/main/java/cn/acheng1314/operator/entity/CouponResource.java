package cn.acheng1314.operator.entity;

import cn.acheng1314.operator.constant.DeviceResourcesEnum;
import cn.acheng1314.operator.constant.DiscountTypeEnum;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠劵资源信息表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName(value = "t_activity_coupon_resource")
public class CouponResource extends Model<CouponResource> {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 活动id
     */
    @TableField(value = "activity_id")
    private Long activityId;

    /**
     * 折扣类型（DISCOUNT:折扣,REDUCE:直减）
     *
     * @see DiscountTypeEnum
     */
    @TableField(value = "discount_type")
    private String discountType;

    /**
     * 优惠详情（折扣：折，直减：元）
     */
    @TableField(value = "discount_detail")
    private BigDecimal discountDetail;

    /**
     * 是否有使用限制：（0：否，1：是）
     */
    @TableField(value = "use_limit")
    private Boolean useLimit;

    /**
     * 限制详情（满----元使用）
     */
    @TableField(value = "limit_detail")
    private BigDecimal limitDetail;

    /**
     * 是否特价叠加使用（0：否，1：是）
     */
    @TableField(value = "is_overlay_use")
    private Boolean isOverlayUse;

    /**
     * 资源类型
     * VOICE("VOICE", "语音包"),
     * LOCAL("LOCAL", "归属地网盘"),
     * INTER("INTER", "国际网盘");
     * 多选用；分号隔开
     *
     * @see DeviceResourcesEnum
     */
    @TableField(value = "resources_types")
    private String resourcesTypes;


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
