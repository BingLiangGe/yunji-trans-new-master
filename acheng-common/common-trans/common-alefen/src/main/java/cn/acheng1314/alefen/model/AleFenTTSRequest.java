package cn.acheng1314.alefen.model;

import lombok.Builder;
import lombok.Getter;

import java.io.Serializable;

@Getter
@Builder
public class AleFenTTSRequest implements Serializable {

    private final String accessToken;

    /**
     * 文本内容
     */
    private final String text;

    /**
     * 该文本的语言
     */
    private final String languageCode;

    /**
     * 音频id
     */
    private final String voiceId;

    /**
     * 地址
     */
    private final String host;

    /**
     * 语速
     */
    //private final String speed;

}
