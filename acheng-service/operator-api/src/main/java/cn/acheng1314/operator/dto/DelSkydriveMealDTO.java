package cn.acheng1314.operator.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@ApiModel("删除网盘套餐包装类")
@AllArgsConstructor
public class DelSkydriveMealDTO implements Serializable {

    @ApiModelProperty(required = true, value = "网盘套餐ID列表", example = "[1,2,3,4]")
    @NotNull(message = "套餐id不存在！请检查！")
    private List<Long> mealIds;

    public DelSkydriveMealDTO() {
    }
}
