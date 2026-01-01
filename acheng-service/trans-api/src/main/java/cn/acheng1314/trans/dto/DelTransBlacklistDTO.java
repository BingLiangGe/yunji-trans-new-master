package cn.acheng1314.trans.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author fangjiawen
 * @date 2020/4/13 13:58
 * @Description:
 */
@Data
@ApiModel("删除黑名单")
public class DelTransBlacklistDTO {

    @ApiModelProperty(required = true, value = "ID列表", example = "[1,2,3,4]")
    @NotNull(message = "信息不存在！请检查！")
    private List<Long> blacklistIds;

}
