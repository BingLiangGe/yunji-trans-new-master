package cn.acheng1314.device.dto.voice;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@ApiModel("查询语音使用记录列表包装")
public class VoiceUseLogPageDTO implements Serializable {

    @ApiModelProperty(required = true, value = "每页条数", example = "15")
    @NotNull(message = "列表查询必须有每页条数！")
    private Long pageSize;

    @ApiModelProperty(required = true, value = "页码", example = "1")
    @NotNull(message = "列表查询必须有页码！")
    private Long pageNum;

    @ApiModelProperty(required = true, value = "余额表id", example = "1")
    @NotNull(message = "id不能为空！")
    private Long balanceId;

    @ApiModelProperty(required = false, value = "源语种名称", example = "中文")
    private String fromName;

    @ApiModelProperty(required = false, value = "目标语种名称", example = "英文")
    private String toName;

    @ApiModelProperty(required = false, value = "开始时间", example = "2020-03-11 22:53:23")
    private LocalDateTime beginTime;

    @ApiModelProperty(required = false, value = "结束时间", example = "2020-03-11 22:53:23")
    private LocalDateTime endTime;


}
