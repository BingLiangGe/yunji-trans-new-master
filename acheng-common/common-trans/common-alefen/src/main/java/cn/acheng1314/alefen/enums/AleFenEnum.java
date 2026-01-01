package cn.acheng1314.alefen.enums;

import lombok.Getter;

/**
 * alefen 翻译类型接口
 */
public enum AleFenEnum {
    /**
     * 登录接口
     */
    login("/login", "/login", "登录"),
    /**
     * 刷新操作token
     */
    refresh("/refresh", "/refresh", "刷新token"),
    /**
     * 文本翻译
     */
    translate("/translate", "/translate", "文本翻译"),
    /**
     * 文本转语音语言支持列表
     */
    tts_languages("/tts_languages", "/tts_languages", "文本转语音语言支持列表"),
    /**
     * 语音识别语言支持列表
     */
    asr_languages("/asr_languages", "/asr_languages", "语音识别语言支持列表"),
    /**
     * 列出可用语音，列出指定语言的可用语音
     */
    voices_list("/voices", "/voices_list", "列出可用语音，列出指定语言的可用语音"),
    /**
     * 列出选定的声音
     */
    get_voices("/voices", "/get_voices", "列出选定的声音"),
    /**
     * 更新选定的声音
     */
    post_voices("/voices", "/post_voices", "更新选定的声音"),
    /**
     * 文本转语音
     */
    tts("/tts", "/tts", "文本转语音"),
    /**
     * 语音转文本
     */
    asr("/asr", "/asr", "语音转文本");

    @Getter
    private final String uri;
    private final String type;
    private final String description;

    AleFenEnum(String uri, String type, String description) {
        this.uri = uri;
        this.type = type;
        this.description = description;
    }

    public static AleFenEnum getAlefenApi(String type) {
        for (AleFenEnum value : AleFenEnum.values()) {
            if (value.type.equals(type)) {
                return value;
            }
        }
        return null;
    }
}
