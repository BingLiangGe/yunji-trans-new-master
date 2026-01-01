package cn.acheng1314.wangyou.callback;


/**
 * 网优消息回调通知
 */
public interface WangYouCallBack {

    void asrResult(String seqTag, Boolean isEnd);

    void ttsResult(String seqTag);

    void asrError(String seqTag);

    void ttsError(String seqTag);

}
