package cn.acheng1314.operator.vo;

import cn.acheng1314.operator.entity.CouponResource;
import cn.acheng1314.operator.entity.DeviceResource;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class ActivityDetaiInfoVO implements Serializable {

    private Long id;

    private String name;

    /**
     * 设备是否激活状态（0：否，1：是）
     */
    private Boolean deviceIsActivate;

    /**
     * 活动介质（设备资源：RESOURCES，优惠劵：COUPON）
     *
     * @see cn.acheng1314.operator.constant.ActivityTypeEnum
     */
    private String activityType;

    /**
     * 活动时间（未激活设备时校验）
     * LONG_TERM：长期
     * SPECIFY_TIME：指定时间
     *
     * @see cn.acheng1314.operator.constant.ExpireTypeEnum
     */
    private String expireType;

    /**
     * 过期时间字符串--未激活设备时校验（只针对指定时间（2020.05.07-2020.08-07））
     */
    private String expireTimeStr;

    /**
     * 设备资源类型
     */
    private DeviceResource deviceResourcesModel;

    /**
     * 优惠劵
     */
    private CouponResource couponResourcesModel;

    /**
     * 区域id
     */
    private Integer regionId;

    /**
     * 设备类型id集合
     */
    private Integer[] deviceTypeIds;

    /**
     * 已激活设备--设备号集合
     */
    private String[] deviceTags;

    /**
     * 状态（false:禁用，true：可用）
     */
    private Boolean status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

}
