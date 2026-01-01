package cn.acheng1314.trans.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class TtsReqDTO implements Serializable {


    /**
     * 源文本
     */
    @ApiModelProperty(required = true, value = "源文本")
    @NotNull(message = "源文本不能为空")
    private String text;

    /**
     * 源语言
     */

    private String lang;

    /**
     * 源语言id
     */
    @ApiModelProperty(required = true, value = "源语言id")
    @NotNull(message = "源语言id不能为空")
    private Long langId;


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
