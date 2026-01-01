package cn.acheng1314.device.dto.share;

import lombok.Data;

/**
 * 语音识别分享model
 */
@Data
public class ASRShareModel {

    private Long time;

    private String content;

    private String sessionId;
}
