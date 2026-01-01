package cn.acheng1314.operator.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@ApiModel(value = "分页查询语音包套餐包装类")
@Data
public class VoiceMealPageDTO {

    @ApiModelProperty(required = true, value = "每页条数", example = "15")
    @NotNull(message = "列表查询必须有每页条数！")
    private Long pageSize;

    @ApiModelProperty(required = true, value = "页码", example = "1")
    @NotNull(message = "列表查询必须有页码！")
    private Long pageNum;

    /**
     * 区域id
     */
    @ApiModelProperty(required = false, value = "渠道", example = "1")
    private Integer regionId;

    /**
     * 状态（0：可用，1：禁用）
     */
    @ApiModelProperty(required = false, value = "状态（false：可用，true：禁用）", example = "true")
    private Boolean status;
}
