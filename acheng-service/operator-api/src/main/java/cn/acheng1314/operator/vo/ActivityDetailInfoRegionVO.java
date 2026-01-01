package cn.acheng1314.operator.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class ActivityDetailInfoRegionVO implements Serializable {

    private Long id;

    /**
     * 活动名称
     */
    private String name;

    /**
     * 过期时间类型
     * LONG_TERM：长期
     * SPECIFY_TIME：指定时间
     *
     * @see cn.acheng1314.operator.constant.ExpireTypeEnum
     */
    private String expireType;

    /**
     * 过期时间字符串（只针对指定时间（2020.05.07-2020.08-07））
     */
    private String expireTimeStr;

    /**
     * 开始时间（只针对指定时间）
     */
    private LocalDateTime beginTime;

    /**
     * 结束时间（只针对指定时间）
     */
    private LocalDateTime endTime;

    /**
     * 设备是否激活状态（0：否，1：是）
     */
    private Boolean deviceIsActivate;

    /**
     * 渠道id
     */
    private Integer regionId;

    /**
     * 设备类型id
     */
    private Integer deviceTypeId;

    /**
     * 活动介质（设备资源：RESOURCES，优惠劵：COUPON）
     *
     * @see cn.acheng1314.operator.constant.ActivityTypeEnum
     */
    private String activityType;

    /**
     * 活动状态（1：可用，0：禁用）
     */
    private Boolean status;

    /**
     * 是否过期（1：是，0：否）
     * 针对未激活设备--激活赠送
     */
    private Boolean isExpire;

    /**
     * 活动描述
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

}
