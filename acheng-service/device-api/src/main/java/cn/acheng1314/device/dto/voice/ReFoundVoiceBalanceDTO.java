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
public class ReFoundVoiceBalanceDTO implements Serializable {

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
     * 语音时长 秒
     */
    @ApiModelProperty(required = true, value = "语音时长（秒）", example = "3600")
    @NotNull(message = "语音时长不能为空！")
    private BigDecimal voiceTime;
}
