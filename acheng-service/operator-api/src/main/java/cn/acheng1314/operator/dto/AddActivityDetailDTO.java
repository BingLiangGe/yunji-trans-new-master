package cn.acheng1314.operator.dto;

import cn.acheng1314.operator.annotations.CheckEnumParam;
import cn.acheng1314.operator.annotations.CheckExpireTime;
import cn.acheng1314.operator.constant.ActivityTypeEnum;
import cn.acheng1314.operator.constant.ExpireTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@ApiModel("添加活动包装类")
@Data
public class AddActivityDetailDTO implements Serializable {

    @ApiModelProperty(required = true, value = "活动名称", example = "测试名称")
    @NotNull(message = "活动名称不能为空！")
    private String name;

    /**
     * 设备是否激活状态（0：否，1：是）
     */
    @ApiModelProperty(required = true, value = "设备激活状态（false:否,true:是）", example = "true")
    @NotNull(message = "设备激活状态不能为空！")
    private Boolean deviceIsActivate;

    /**
     * 活动介质（设备资源：RESOURCES，优惠劵：COUPON）
     *
     * @see cn.acheng1314.operator.constant.ActivityTypeEnum
     */
    @ApiModelProperty(required = true, value = "活动介质", example = "RESOURCES")
    @NotNull(message = "活动介质不能为空！")
    @CheckEnumParam(message = "活动介质格式不合法！", clazz = ActivityTypeEnum.class)
    private String activityType;

    /**
     * 活动时间（未激活设备时校验）
     * LONG_TERM：长期
     * SPECIFY_TIME：指定时间
     *
     * @see cn.acheng1314.operator.constant.ExpireTypeEnum
     */
    @ApiModelProperty(required = false, value = "活动时间", example = "LONG_TERM")
    @CheckEnumParam(message = "活动时间类型不合法！", clazz = ExpireTypeEnum.class)
    private String expireType;

    /**
     * 过期时间字符串--未激活设备时校验（只针对指定时间（2020.05.07-2020.08-07））
     */
    @ApiModelProperty(required = false, value = "过期时间", example = "2020.05.07-2020.08-07")
    @CheckExpireTime
    private String expireTimeStr;

    /**
     * 设备资源类型  activityType=RESOURCES校验+
     */
    private DeviceResourcesModel deviceResourcesModel;

    /**
     * 优惠劵 activityType=COUPON交易
     */
    private CouponResourcesModel couponResourcesModel;

    /**
     * 活动状态（true：可用，false：禁用） 未激活设备校验
     */
    @ApiModelProperty(required = false, value = "活动状态（true：可用，false：禁用）", example = "true")
    private Boolean status;

    /**
     * 渠道
     */
    @ApiModelProperty(required = false, value = "渠道", example = "1")
    private Integer regionId;

    /**
     * 设备类型id集合（使用;分号分割）
     */
    @ApiModelProperty(required = false, value = "设备类型id集合", example = "[1,2]")
    private Integer[] deviceTypeIds;

    /**
     * 已激活设备--设备号集
     */
    @ApiModelProperty(required = false, value = "设备号集合", example = "[\"123\",\"456\"]")
    private String[] deviceTags;
}
