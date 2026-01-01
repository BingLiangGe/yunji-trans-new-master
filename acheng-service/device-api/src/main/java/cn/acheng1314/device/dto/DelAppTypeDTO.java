package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author cheng
 */
@Data
@ApiModel("删除APP类型请求包装实体")
public class DelAppTypeDTO implements Serializable {
    @ApiModelProperty(required = true, value = "app类型id", example = "1")
    @NotNull(message = "删除app类型必须要有id")
    private Integer id;
}
