package cn.acheng1314.trans.enums;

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
     * 数据预热
     */
    trans_asr_warm_up("trans_asr_warm_up", "语音转文本"),

    /**
     * 语音转文本，压缩
     */
    rasr("rasr", "语音转文本"),

    /**
     * 语音转文本，压缩
     */
    ats("ats", "语音转语音"),

    /**
     * 语音实时转文本
     */
    stn("stn", "语音实时转文本"),

    /**
     * 图片翻译
     */
    ocr("ocr", "图片翻译"),

    /**
     * 心跳ping数据
     */
    ping("ping", "ping心跳数据"),

    /**
     * 心跳ping数据
     */
    p2p("p2p", "点对点发送指令"),

    /**
     * tt+tts组合指令
     */
    ts("ts", "tt+tts组合指令"),

    /**
     * asr+tt
     */
    at("at", "asr+tt组合指令"),

    /**
     * im聊天通讯指令
     */
    im("im", "im聊天通讯指令"),

    /**
     * im聊天通讯指令
     */
    ack("ack", "点对点发送消息确认指令"),
    /**
     * tt+tts 快捷用语指令
     */
    quick("quick","快捷用语聊天指令");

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
