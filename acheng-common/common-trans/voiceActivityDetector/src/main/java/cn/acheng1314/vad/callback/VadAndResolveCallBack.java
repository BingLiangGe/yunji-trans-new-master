package cn.acheng1314.vad.callback;

import cn.acheng1314.vad.model.SlicesModel;

/**
 * vad检测出静音发起的回调
 */
public interface VadAndResolveCallBack {
    /**
     * 出现静音
     * 切割静音之前的所有流为一个单独的byteArray并且解析该音频
     *
     * @param model 出现静音之前的所有流组成的byteArray并且解析该音频组合的对象
     */
    void isSilence(SlicesModel model);

}
