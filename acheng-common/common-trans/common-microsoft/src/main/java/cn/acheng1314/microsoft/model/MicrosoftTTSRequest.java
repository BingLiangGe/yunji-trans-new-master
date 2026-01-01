package cn.acheng1314.microsoft.model;

import acheng1314.cn.enums.AudioFormatEnum;
import lombok.Builder;
import lombok.Getter;

import java.io.Serializable;

@Getter
@Builder
public class MicrosoftTTSRequest implements Serializable {

    /**
     * 文本内容
     */
    private final String text;

    /**
     * 语言code
     */
    private final String languageCode;

    /**
     * 音频声音
     */
    private final String gender;

    /**
     * 音频名称
     */
    private final String voiceName;

    /**
     * 音频格式
     */
    private final AudioFormatEnum audioFormat;
}
