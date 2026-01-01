package cn.acheng1314.trans.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class TtReqDTO implements Serializable {
    /**
     * 翻译源文本
     */
    @ApiModelProperty(required = true, value = "翻译文本", example = "i'm Chinese.")
    @NotNull(message = "翻译源文不能为空")
    private String text;
    /**
     * 源语言code
     */
    private String from;
    /**
     * 源语言id
     */
    @ApiModelProperty(required = true, value = "源语言ID", example = "26")
    @NotNull(message = "源语言ID不能为空")
    private Long fromId;
    /**
     * 译文语言code
     */
    private String to;
    /**
     * 译文语言id
     */
    @ApiModelProperty(required = true, value = "目标语言ID", example = "122")
    @NotNull(message = "目标语言ID不能为空")
    private Long toId;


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
