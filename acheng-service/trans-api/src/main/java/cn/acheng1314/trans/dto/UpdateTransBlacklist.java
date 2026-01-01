package cn.acheng1314.trans.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author fangjiawen
 * @date 2020/4/14 10:31
 * @Description:
 */
@Data
@ApiModel("更新黑名单")
public class UpdateTransBlacklist implements Serializable {

    @ApiModelProperty(required = true, value = "id", example = "1")
    @NotNull(message = "唯一标识不能为空！")
    private Long id;

    @ApiModelProperty(required = true, value = "是否解锁", example = "true")
    @NotNull(message = "锁定标识不能为空！")
    private Boolean isLock;

}
