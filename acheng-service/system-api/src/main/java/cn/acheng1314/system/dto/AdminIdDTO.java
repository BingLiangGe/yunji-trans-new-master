package cn.acheng1314.system.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

@Data
@ApiModel("管理员id信息包装")
@NoArgsConstructor
@AllArgsConstructor
public class AdminIdDTO {

    @ApiModelProperty(required = true, value = "管理员id", example = "1")
    @NotNull(message = "管理员id不存在")
    private Long adminId;

}
