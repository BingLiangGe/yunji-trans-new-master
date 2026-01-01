package com.yunji.ws.enums;

import lombok.Getter;

/**
 * webSocket消息处理控制器
 *
 * @author cheng
 */
public enum ActionEnum {

    /**
     * 文本翻译
     */
    tt("tt", "文本翻译"),

    /**
     * 文本转语音，压缩
     */
    tts("tts", "文本转语音"),

    /**
     * 语音转文本，压缩
     */
    asr("asr", "语音转文本"),

    /**
     * 图片翻译
     */
    ocr("ocr", "图片翻译"),

    /**
     * 心跳ping数据
     */
    ping("ping", "ping心跳数据");


    @Getter
    private final String action;
    private final String msg;

    ActionEnum(String action, String msg) {
        this.action = action;
        this.msg = msg;
    }

    public static ActionEnum getAction(String action) {
        for (ActionEnum value : ActionEnum.values()) {
            if (value.action.equalsIgnoreCase(action)) {
                return value;
            }
        }
        return null;
    }
}
