package cn.acheng1314.operator.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@ApiModel("删除活动明细")
@Data
public class DelActivityDetailDTO implements Serializable {

    @ApiModelProperty(required = true, value = "明细ID列表", example = "[1,2,3,4]")
    @NotNull(message = "明细不存在！请检查！")
    private List<Long> detailIds;

    public DelActivityDetailDTO() {
    }

}
