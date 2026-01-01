package cn.acheng1314.trans.ats.wangyou.model;

import java.io.Serializable;

/**
 * 网优的响应数据
 */
public class WangYouAsrResponse implements Serializable {

    /**
     * 响应操作标示：startAsr，可以发送asr数据，asrResult：asr识别结果，tts：tts合成结果
     */
    private String action;

    private String msg;

    /**
     * 响应吗：0位成功，其他失败
     */
    private Integer code;

    /**
     * 操作结果
     */
    private String data;

    private Integer isLast;

    public transient final static String ASR_START = "startAsr";
    public transient final static String ASR_SEND_END = "endAsr";
    public transient final static String ASR_END = "asrResult";
    public transient final static String TTS = "tts";
    public transient final static String SEND_AUDIO = "sendAudio";

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Integer getIsLast() {
        return isLast;
    }

    public void setIsLast(Integer isLast) {
        this.isLast = isLast;
    }
}
