package cn.acheng1314.operator.dto;

import cn.acheng1314.device.constant.SkydriveTypeEnum;
import cn.acheng1314.operator.annotations.CheckEnumParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@ApiModel(value = "分页查询网盘套餐包装类")
@Data
public class SkydriveMealPageDTO {

    @ApiModelProperty(required = true, value = "每页条数", example = "15")
    @NotNull(message = "列表查询必须有每页条数！")
    private Long pageSize;

    @ApiModelProperty(required = true, value = "页码", example = "1")
    @NotNull(message = "列表查询必须有页码！")
    private Long pageNum;

    /**
     * 网盘类型
     *
     * @see cn.acheng1314.device.constant.SkydriveTypeEnum
     */
    @ApiModelProperty(required = true, value = "网盘类型", example = "LOCAL")
    @NotNull(message = "网盘类型不能为空！")
    @CheckEnumParam(message = "网盘类型格式不合法！", clazz = SkydriveTypeEnum.class)
    private String type;

    /**
     * 渠道
     */
    @ApiModelProperty(required = false, value = "渠道", example = "1")
    private Integer regionId;

    /**
     * 状态（0：可用，1：禁用）
     */
    @ApiModelProperty(required = false, value = "状态（true：可用，false：禁用）", example = "true")
    private Boolean status;
}
