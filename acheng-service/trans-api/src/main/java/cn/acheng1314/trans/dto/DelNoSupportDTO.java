package cn.acheng1314.trans.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@ApiModel("删除区域不支持翻译类型")
public class DelNoSupportDTO implements Serializable {

    @ApiModelProperty(required = true, value = "语种集合", example = "[1,2,3]")
    @NotNull(message = "删除的id不能为空，必须存在")
    private List<Long> ids;
}
