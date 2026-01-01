package cn.acheng1314.niu.model;

import lombok.Builder;
import lombok.Getter;

import java.io.Serializable;

/**
 * 小牛翻译传参
 */
@Getter
@Builder
public class NiuTTRequest implements Serializable {

    /**
     * 请求id（唯一）
     */
    private final String requestId;

    /**
     * 小牛apikey
     */
    private final String apiKey;

    /**
     * 源语言code
     */
    private final String sourcesLanguageCode;

    /**
     * 目标语言code
     */
    private final String targetLanguageCode;

    /**
     * 文本内容
     */
    private final String text;

    /**
     * 地址
     */
    private final String host;
}
