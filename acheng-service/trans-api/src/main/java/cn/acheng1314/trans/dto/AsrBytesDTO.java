package cn.acheng1314.trans.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@ApiModel("asr分组数据")
public class AsrBytesDTO implements Serializable {
    /**
     * 语音数据
     */
    @ApiModelProperty(required = true, value = "语音字节数据")
    @NotNull(message = "语音数据不能为空")
    private byte[] pcmData;

    /**
     * 语音数据
     */
    @ApiModelProperty(required = true, value = "语音字节数据")
    private List<String> hexData;

    /**
     * 源语言id
     */
    @ApiModelProperty(required = true, value = "源语言id")
    @NotNull(message = "源语言id不能为空")
    private Long langId;
    /**
     * 源语言code
     */
    private String lang;


    /**
     * 访问的ip
     */
    @ApiModelProperty(required = true, value = "调用翻译的ip地址")
    @NotNull(message = "ip不能为空")
    private String ip;

    /**
     * 调用的设备号
     */
    @ApiModelProperty(required = true, value = "设备id", example = "12345213")
    @NotNull(message = "设备号不能为空")
    private String deviceId;
}
