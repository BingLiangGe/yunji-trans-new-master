package cn.acheng1314.user.dto;

import acheng1314.cn.util.RegexUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

@ApiModel(value = "用户修改入参")
@Data
public class UserEditDTO {

    @NotNull(message = "用户ID不能为空")
    @ApiModelProperty(required = true,value = "用户id",example = "96")
    private Long id;

    @NotNull(message = "手机号不能为空")
    @Pattern(regexp = RegexUtils.REGEX_MOBILE_EXACT, message = "不正确的手机号")
    private String mobile;
}
