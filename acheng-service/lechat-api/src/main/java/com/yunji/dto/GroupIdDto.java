package com.yunji.dto;

import javax.validation.constraints.NotBlank;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("群详情")
public class GroupIdDto {
    @ApiModelProperty(required = true, value = "群groupUid", example = "126782")
    @NotBlank(message = "群groupUid不能为空")
    String groupUid;
    @ApiModelProperty(required = true, value = "群id", example = "121234a")
    @NotBlank(message = "群tid不能为空")
    String tid;
}
