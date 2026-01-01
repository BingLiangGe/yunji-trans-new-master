package cn.acheng1314.operator.dto;

import cn.acheng1314.operator.annotations.CheckEnumParam;
import cn.acheng1314.operator.constant.ActivityTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

@ApiModel("分页查询包装类")
@Data
public class ActivityDetailPageDTO implements Serializable {

    @ApiModelProperty(required = true, value = "每页条数", example = "15")
    @NotNull(message = "列表查询必须有每页条数！")
    private Long pageSize;

    @ApiModelProperty(required = true, value = "页码", example = "1")
    @NotNull(message = "列表查询必须有页码！")
    private Long pageNum;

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
    @ApiModelProperty(required = false, value = "活动介质", example = "RESOURCES")
    @CheckEnumParam(message = "活动介质格式不合法！", clazz = ActivityTypeEnum.class)
    private String activityType;

    /**
     * 状态（false:禁用，true：可用）
     */
    @ApiModelProperty(required = false, value = "状态（false:禁用，true：可用）", example = "true")
    private Boolean status;


    @ApiModelProperty(required = false, value = "开始时间", example = "2020-03-11 22:53:23")
    private LocalDateTime beginTime;

    @ApiModelProperty(required = false, value = "结束时间", example = "2020-03-11 22:53:23")
    private LocalDateTime endTime;


}
