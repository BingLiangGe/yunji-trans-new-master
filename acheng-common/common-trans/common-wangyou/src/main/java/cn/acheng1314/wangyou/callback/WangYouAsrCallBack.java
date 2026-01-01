package cn.acheng1314.wangyou.callback;

import cn.acheng1314.wangyou.model.WangYouAsrDTO;
import cn.acheng1314.wangyou.model.WangYouTtsDTO;

/**
 * 网优ASR消息回调通知
 */
public interface WangYouAsrCallBack {

    void asrCanDoing(String seqTag, String deviceToken);

    void asrResult(String seqTag, String imei, String deviceToken, String data, Boolean isEnd, Integer index);

    void asrError(String seqTag, String errorMsg);

}
