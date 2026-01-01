package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@ApiModel("删除app更新请求包装信息")
public class DelAppUpdateDTO implements Serializable {

    @ApiModelProperty(required = true, value = "待删除的id集合", example = "[1,2,3,4,5]")
    @NotNull(message = "删除app更新缺少id信息")
    private List<Integer> ids;


}
