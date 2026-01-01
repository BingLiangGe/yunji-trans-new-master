package cn.acheng1314.user.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@ApiModel(value = "根据ID查询用户入参")
@Data
public class UserQueryDTO {

    @ApiModelProperty(required = true, value = "用户ID", example = "6")
    @NotNull(message = "用户ID不能为空", groups = queryById.class)
    private Long id;

    @ApiModelProperty(required = true, value = "手机号", example = "10086")
    @NotNull(message = "手机号不能为空", groups = queryByMobile.class)
    private String mobile;

    public UserQueryDTO(@NotNull(message = "用户ID不能为空", groups = queryById.class) Long id) {
        this.id = id;
    }

    public UserQueryDTO(@NotNull(message = "手机号不能为空", groups = queryByMobile.class) String mobile) {
        this.mobile = mobile;
    }

    public UserQueryDTO(@NotNull(message = "用户ID不能为空", groups = queryById.class) Long id, @NotNull(message = "手机号不能为空", groups = queryByMobile.class) String mobile) {
        this.id = id;
        this.mobile = mobile;
    }

    public UserQueryDTO() {
    }

    /**
     * 分组定义
     */
    public interface queryById {
    }

    public interface queryByMobile {
    }

}
