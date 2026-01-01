package cn.acheng1314.system.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@ApiModel(value = "单个用户查询入参")
@Data
public class AdminUserQueryOneDTO {

    @ApiModelProperty(required = true, value = "用户ID", example = "6")
    @NotNull(message = "用户ID不能为空", groups = queryById.class)
    private Long id;

    @ApiModelProperty(required = true, value = "手机号", example = "admin007")
    @NotNull(message = "用户名不能为空", groups = queryByUsername.class)
    private String username;

    @ApiModelProperty(required = true, value = "手机号", example = "10086")
    @NotNull(message = "手机号不能为空", groups = queryByMobile.class)
    private String mobile;

    /**
     * 分组定义
     */
    public interface queryById {
    }

    public interface queryByUsername {
    }

    public interface queryByMobile {
    }

}
