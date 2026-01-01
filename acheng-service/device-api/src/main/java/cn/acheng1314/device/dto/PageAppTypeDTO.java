package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 分页获取app类型包装信息
 *
 * @author cheng
 */
@Data
@ApiModel("分页获取app类型包装信息")
public class PageAppTypeDTO implements Serializable {

    @ApiModelProperty(required = true, value = "每页条数", example = "15")
    @NotNull(message = "列表查询必须有每页条数！")
    private Long pageSize;

    @ApiModelProperty(required = true, value = "页码", example = "1")
    @NotNull(message = "列表查询必须有页码！")
    private Long pageNum;

    private String name;

    /**
     * app类型：1整包，2拆分包
     */
    private Integer type;

    private Integer deviceType;

}
