package cn.acheng1314.trans.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 翻译服务通道
 */
@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class TransChannelVO implements Serializable {

    private Integer id;
    /**
     * 通道名称
     */
    private String channelName;

    /**
     * 通道code
     */
    private String channelCode;

    /**
     * 通道tts请求返回的音频格式
     */
    private String ttsAudioFormat;

    /**
     * 通道支持异步转写的音频格式
     */
    private List<String> aasrAudioFormat;

    /**
     * 异步转写支持文件流上传还是，文件地址上传
     * byte 或者 url
     */
    private String aasrByteOrUrl;


    /**
     * 通道tts请求返回的音频采样率
     */
    private Integer ttsAudioRate;

    /**
     * asr服务预热到期时间（分钟）
     */
    private Integer asrPreheatTime;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    private LocalDateTime updateTime;


}