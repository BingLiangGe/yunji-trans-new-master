package cn.acheng1314.baidu.enums;

/**
 * 百度asr识别音频采样率枚举
 */
public enum AudioRateEnum {

    RATE16000("16000"),
    RATE8000("8000");

    private final String rate;

    AudioRateEnum(String rate) {
        this.rate = rate;
    }

    public String getRate() {
        return String.format("rate=%s", rate);
    }
}
