package cn.acheng1314.user.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@ApiModel(value = "用户重置密码入参")
@Data
public class UserResetPasswordDTO {

    @NotNull(message = "用户ID不能为空")
    @ApiModelProperty(required = true,value = "用户id",example = "96")
    private Long id;
}
