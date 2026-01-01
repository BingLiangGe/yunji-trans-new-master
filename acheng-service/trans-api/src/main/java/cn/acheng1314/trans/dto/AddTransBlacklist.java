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
@ApiModel("添加黑名单")
public class AddTransBlacklist implements Serializable {

    @ApiModelProperty(required = true, value = "IP地址", example = "127.0.0.1")
    @NotNull(message = "ip地址不能为空！")
    private String ip;

}
