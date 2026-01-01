package cn.acheng1314.trans.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author fangjiawen
 * @date 2020/4/14 10:53
 * @Description:
 */
@Data
@ApiModel("分页查询黑名单地址")
public class TransBlacklistPageDTO implements Serializable {

    @ApiModelProperty(required = true, value = "每页条数", example = "15")
    @NotNull(message = "列表查询必须有每页条数！")
    private Long pageSize;

    @ApiModelProperty(required = true, value = "页码", example = "1")
    @NotNull(message = "列表查询必须有页码！")
    private Long pageNum;

    @ApiModelProperty(required = false, value = "IP地址", example = "127.0.0.1")
    private String ip;

    @ApiModelProperty(required = false, value = "简称", example = "true")
    private Boolean isLock;

}
