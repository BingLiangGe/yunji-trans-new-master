package cn.acheng1314.operator.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 根据设备类型或区域信息查询活动信息包装类
 */
@Data
public class GetActivityByRegionOrTypeDTO implements Serializable {

    /**
     * 区域id
     */
    @NotNull(message = "区域id不能为空！")
    private Integer regionId;

    /**
     * 设备类型id
     */
    @NotNull(message = "设备类型id不能为空！")
    private Integer deviceTypeId;

    /**
     * 活动介质（设备资源：RESOURCES，优惠劵：COUPON）
     *
     * @see cn.acheng1314.operator.constant.ActivityTypeEnum
     */
    private String activityType;

    /**
     * 设备是否激活状态（false：否，true：是）
     */
    @NotNull(message = "设备是否激活状态不能为空！")
    private Boolean deviceIsActivate;

    /**
     * 设备编号
     */
    @NotEmpty(message = "设备编号不能为空！")
    private String deviceTag;

}
