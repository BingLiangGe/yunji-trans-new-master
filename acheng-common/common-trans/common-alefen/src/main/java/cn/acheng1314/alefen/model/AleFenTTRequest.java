package cn.acheng1314.alefen.model;

import lombok.Builder;
import lombok.Getter;

import java.io.Serializable;

@Getter
@Builder
public class AleFenTTRequest implements Serializable {

    /**
     * token
     */
    private final String accessToken;

    /**
     * 文本内容
     */
    private final String text;

    /**
     * 目标语言
     */
    private final String targetLanguageCode;

    /**
     * 源语言
     */
    private final String sourcesLanguageCode;

    /**
     * 请求地址
     */
    private final String host;
}
