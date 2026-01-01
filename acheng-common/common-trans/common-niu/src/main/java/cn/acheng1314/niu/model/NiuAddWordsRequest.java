package cn.acheng1314.niu.model;

import lombok.Builder;
import lombok.Getter;

import java.io.Serializable;

/**
 * 小牛翻译传参
 */
@Getter
@Builder
public class NiuAddWordsRequest implements Serializable {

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
     * 源文本内容
     */
    private final String sourceText;

    /**
     * 目标文本内容
     */
    private final String targetText;
}
