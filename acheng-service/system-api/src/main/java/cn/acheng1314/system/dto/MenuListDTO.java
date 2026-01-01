package cn.acheng1314.system.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("用户ID列表查询菜单列表")
public class MenuListDTO implements Serializable {

    @ApiModelProperty(required = true, value = "用户ID列表", example = "[1,2,3]")
    @NotEmpty(message = "用户ID不能为空")
    private List<Long> userIds;


}
