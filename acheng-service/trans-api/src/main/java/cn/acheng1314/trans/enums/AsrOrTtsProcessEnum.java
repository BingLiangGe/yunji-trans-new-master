package cn.acheng1314.trans.enums;

import lombok.Getter;

public enum AsrOrTtsProcessEnum {
    /**
     * asr/tts开始标记
     */
    start("start", "开始"),

    /**
     * asr/tts处理中标记
     */
    doing("doing", "处理中"),

    /**
     * asr/tts结束标记
     */
    end("end", "结束");

    @Getter
    private final String flag;
    private final String msg;

    AsrOrTtsProcessEnum(String flag, String msg) {
        this.flag = flag;
        this.msg = msg;
    }

    public static AsrOrTtsProcessEnum getByFlag(String flag) {
        for (AsrOrTtsProcessEnum value : AsrOrTtsProcessEnum.values()) {
            if (value.flag.equalsIgnoreCase(flag)) {
                return value;
            }
        }
        return null;
    }
}
