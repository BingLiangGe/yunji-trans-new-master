package cn.acheng1314.system.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel("删除菜单或者按钮实体")
public class DelMenuOrButtonDTO implements Serializable {

    @ApiModelProperty(required = true, value = "菜单或按钮Id", example = "10")
    @NotNull(message = "删除菜单或者按钮必须有id")
    private Integer id;

}
