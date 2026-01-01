package cn.acheng1314.vad.callback;

/**
 * vad检测出静音发起的回调
 */
public interface VadCallBack {
    /**
     * 出现静音
     * 切割静音之前的所有流为一个单独的byteArray发起回调
     * @param bytes 出现静音之前的所有流组成的byteArray
     */
    void isSilence(byte[] bytes);
}
