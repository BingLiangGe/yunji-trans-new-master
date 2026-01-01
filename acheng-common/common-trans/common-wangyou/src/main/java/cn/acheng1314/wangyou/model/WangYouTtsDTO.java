package cn.acheng1314.wangyou.model;

import acheng1314.cn.enums.AudioFormatEnum;
import cn.acheng1314.wangyou.callback.WangYouTtsCallBack;

import java.io.Serializable;

/**
 * 网优的asr收集器，如果错误才抛出，正确的时候直接清理结果
 */
public class WangYouTtsDTO implements Serializable {

    public String seqTag;

    public String imei;

    public String langCode;

    public AudioFormatEnum audioFormat;

    public String deviceToken;

    public String ttsData;

    public WangYouTtsCallBack callBack;

    /**
     * asr识别成功后需要重置这个缓冲区
     */
    public void rest() {
        this.langCode = null;
        this.audioFormat = null;
        this.deviceToken = null;
        this.ttsData = null;
    }

}
