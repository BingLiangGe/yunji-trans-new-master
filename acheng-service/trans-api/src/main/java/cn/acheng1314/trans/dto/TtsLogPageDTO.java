package cn.acheng1314.trans.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * tts日志分页
 */
@Data
@ApiModel("分页查询")
public class TtsLogPageDTO implements Serializable {

    @ApiModelProperty(required = true, value = "每页条数", example = "15")
    @NotNull(message = "列表查询必须有每页条数！")
    private Long pageSize;

    @ApiModelProperty(required = true, value = "页码", example = "1")
    @NotNull(message = "列表查询必须有页码！")
    private Long pageNum;

    @ApiModelProperty(required = false, value = "设备id", example = "1")
    private String deviceId;

    @ApiModelProperty(required = false, value = "渠道简称", example = "cn")
    private String regionType;

    @ApiModelProperty(required = false, value = "源语种Id", example = "1")
    private Long fromId;

    @ApiModelProperty(required = false, value = "目标语种Id", example = "1")
    private Long toId;

    @ApiModelProperty(required = false, value = "创建时间", example = "2020-03-11 22:53:23")
    private LocalDateTime createTime;

    @ApiModelProperty(required = false, value = "更新时间", example = "2020-03-11 22:53:23")
    private LocalDateTime updateTime;
}
