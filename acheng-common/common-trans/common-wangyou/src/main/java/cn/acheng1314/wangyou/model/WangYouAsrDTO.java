package cn.acheng1314.wangyou.model;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.enums.AudioRateEnum;
import cn.acheng1314.wangyou.callback.WangYouAsrCallBack;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 网优的asr收集器，如果错误才抛出，正确的时候直接清理结果
 */
public class WangYouAsrDTO implements Serializable {

    public String seqTag;

    public String imei;

    public String langCode;

    public AudioFormatEnum audioFormat;

    public AudioRateEnum audioRate;

    public String deviceToken;

    public List<byte[]> asrData = new ArrayList<>();

    public Boolean isEnd;

    public WangYouAsrCallBack callBack;

    /**
     * asr识别成功后需要重置这个缓冲区
     */
    public void rest() {
        this.imei = null;
        this.langCode = null;
        this.audioFormat = null;
        this.audioRate = null;
        this.deviceToken = null;
        this.asrData.clear();
        this.isEnd = null;
    }

}
