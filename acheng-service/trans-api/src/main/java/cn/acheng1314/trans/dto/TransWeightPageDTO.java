package cn.acheng1314.trans.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/5/7 20:33
 * @Version: 1.0
 */
@Getter
@Setter
public class TransWeightPageDTO {

    /**
     * 服务名
     */
    @NotBlank(message = "transType不能为空")
    private String transType;

    @ApiModelProperty(required = true, value = "每页条数", example = "15")
    @NotNull(message = "列表查询必须有每页条数！")
    private Long pageSize;

    @ApiModelProperty(required = true, value = "页码", example = "1")
    @NotNull(message = "列表查询必须有页码！")
    private Long pageNum;
}
