package cn.acheng1314.microsoft.model;

import lombok.Builder;
import lombok.Getter;

import java.io.Serializable;

@Getter
@Builder
public class MicrosoftTTRequest implements Serializable {

    /**
     * 内容
     */
    private final String text;

    /**
     * 源语言code
     */
    private final String sourcesLanguageCode;

    /**
     * 目标语言code
     */
    private final String targetLanguageCode;

}
