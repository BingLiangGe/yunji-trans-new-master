package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 翻译服务通道
 */
@Data
public class TransChannelDTO {

    @NotNull(message = "channelId不能为空")
    private Integer id;


    @NotBlank(message = "channelName不能为空")
    private String channelName;

    /**
     * 预热时间（分钟）最高不能超过60，最小不能少于1
     */
    @NotNull(message = "asrPreheatTime可以为[-1]代表无ASR功能，但不能为空")
    private Integer asrPreheatTime;

    /**
     * 翻译通道返回的TTS音频格式
     */
    private String ttsAudioFormat;

    /**
     * 翻译通道返回的TTS音频采样率
     */
    private Integer ttsAudioRate;

    /**
     * 异步转写创建转写任务请求的方式
     */
    private String aasrByteOrUrl;

    /**
     * 异步转写支持的文件列表
     */
    private List<String> aasrAudioFormat;
}