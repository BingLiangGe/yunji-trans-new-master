package cn.acheng1314.trans.websoket.direct.core;

import acheng1314.cn.enums.AudioFormatEnum;


/**
 * 网优链接池抽象控制器
 */
public interface WyPool {

    /**
     * 发送asr开始标记
     *
     * @param seq
     * @param langCode
     * @param dialect
     * @param audioFormat
     */
    void asrStart(String seq, String token, String langCode, String dialect, AudioFormatEnum audioFormat);

    /**
     * 发送asr数据
     *
     * @param seq
     * @param audioBytes
     */
    void sendAsr(String seq, byte[] audioBytes);

    /**
     * 发送asr结束标记
     */
    void endAsr(String seq);

    /**
     * tts请求
     */
    void tts(String seq, String token, String langCode, String dialect, String text);
}