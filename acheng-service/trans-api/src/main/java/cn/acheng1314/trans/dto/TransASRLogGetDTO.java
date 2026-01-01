package cn.acheng1314.trans.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * ASR查询日志
 */
@Data
public class TransASRLogGetDTO {

    @ApiModelProperty(required = true, value = "创建为uuid", example = "abcdasadfasdf")
    @NotNull(message = "id不能为空，必须唯一")
    private String id;
}
