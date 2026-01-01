package cn.acheng1314.trans.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.io.Serializable;

/**
 * websocket 数据包装
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ControlDTO implements Serializable {

    /**
     * 默认响应这个字段为成功
     */
    private Integer code = HttpStatus.OK.value();

    /**
     * 默认响应这个字段为成功
     */
    private String msg;

    /**
     * 操作类型
     */
    private String action;

    private StringMsgDTO data;

    /**
     * 标记，在上送asr和ocr的操作的时候，会有start/doing/end类型
     */
    private String flag;


    /**
     * request,response
     */
    private String method;

    /**
     * 时间戳和设备标记，用下划线分割
     */
    private String seq;

    /**
     * 是否加密
     */
    private Boolean isEncrypt;

    /**
     * 音频流格式 例如（wav,mp3）
     */
    private String ttsAudioFormat;

    /**
     * asr音频流格式 例如（wav,mp3,pcm,opus）
     */
    private String asrAudioFormat;

    /**
     * tts返回音频的方式 stream-返回hex字符串流 url-返回音频公网访问地址
     */
    private String returnDataType = "stream";

    /**
     * 接收者DeviceTag
     */
    private String receiver;

}
