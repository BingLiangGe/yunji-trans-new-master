package cn.acheng1314.wangyou.callback;

/**
 * 网优tts消息回调通知
 */
public interface WangYouTtsCallBack {

    void ttsResult(String seqTag, String imei, String deviceToken, String data);

    void ttsError(String seqTag, String errorMsg);

}
