package cn.acheng1314.device.dto.voice;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("减少语音记录包装类")
public class ReduceVoiceBalanceDTO implements Serializable {

    /**
     * 渠道（区域id）
     */
    @ApiModelProperty(required = true, value = "渠道", example = "1")
    @NotNull(message = "渠道不能为空！")
    private Integer regionId;

    /**
     * 设备唯一标识
     */
    @ApiModelProperty(required = true, value = "设备唯一标识", example = "AF00001")
    @NotNull(message = "设备唯一标识不能为空！")
    private String deviceTag;

    /**
     * 文件名
     */
    @ApiModelProperty(required = true, value = "文件名", example = "1252455.mp3")
    @NotNull(message = "文件名不能为空！")
    private String fileName;

    /**
     * 源语种名称
     */
    @ApiModelProperty(required = true, value = "源语种名称", example = "中文")
    @NotNull(message = "源语种名称不能为空！")
    private String fromName;

    /**
     * 目标语种名称
     */
    @ApiModelProperty(required = true, value = "目标语种名称", example = "中文")
    @NotNull(message = "目标语种名称不能为空！")
    private String toName;

    /**
     * 语音时长 秒
     */
    @ApiModelProperty(required = true, value = "语音时长（秒）", example = "3600")
    @NotNull(message = "语音时长不能为空！")
    private BigDecimal voiceTime;
}
