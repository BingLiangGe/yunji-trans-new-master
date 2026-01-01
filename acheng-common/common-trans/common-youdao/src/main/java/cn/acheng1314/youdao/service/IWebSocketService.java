package cn.acheng1314.youdao.service;

import acheng1314.cn.enums.StnStatusEnum;
import lombok.SneakyThrows;

/**
 * 有道websocket的asr服务
 */
public interface IWebSocketService {

    /**
     * 创建网易有道智云的实时语音翻译ws
     *
     * @param tag
     * @param host
     * @param appKey
     * @param appSecret
     * @param from
     * @param to
     * @return
     */
    Boolean createWs(String tag, String host, String appKey, String appSecret, String from, String to);

    @SneakyThrows
    void sendBinary(String tag, byte[] bytes);

    /**
     * 强制关闭并 移除 ws连接，慎用
     *
     * @param tag
     */
    void remove(String tag);

    /**
     * 正常关闭长链接 推荐使用
     *
     * @param tag
     */
    void end(String tag);

    /**
     * 变更翻译内容
     *
     * @param tag    唯一标签
     * @param source asr识别内容
     * @param aim    翻译结果
     */
    void notifyTrans(String tag, Boolean partial, int segId, String source, String aim, StnStatusEnum statusEnum);
}
