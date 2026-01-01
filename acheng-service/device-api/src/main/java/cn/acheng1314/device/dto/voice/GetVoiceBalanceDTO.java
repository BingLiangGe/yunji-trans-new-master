package cn.acheng1314.device.dto.voice;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("查询语音包余额包装")
public class GetVoiceBalanceDTO implements Serializable {

    @ApiModelProperty(required = true, value = "设备唯一标识", example = "AF0001")
    @NotNull(message = "设备唯一标识")
    private String deviceTag;

    @ApiModelProperty(required = true, value = "渠道", example = "1")
    @NotNull(message = "区域id")
    private Integer regionId;

}
