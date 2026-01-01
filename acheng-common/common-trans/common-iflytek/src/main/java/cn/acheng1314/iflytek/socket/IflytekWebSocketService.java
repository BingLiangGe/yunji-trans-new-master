package cn.acheng1314.iflytek.socket;

import acheng1314.cn.enums.StnStatusEnum;
import lombok.SneakyThrows;

import java.util.concurrent.CountDownLatch;

/**
 * 科大讯飞websocket的asr服务
 */
public interface IflytekWebSocketService {

    CountDownLatch getCountDownLatch(String tag);

    Boolean getEndFlag(String tag);

    /**
     * 创建科大讯飞的实时语音翻译ws
     *
     * @param tag
     * @param host
     * @param appId
     * @return
     */
    Boolean createWs(String tag, String host, String appId, String secretKey);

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
     * @param tag        唯一标签
     * @param segId      顺序
     * @param source     识别结果
     * @param statusEnum 识别状态
     */
    void notifyTrans(String tag, int segId, String source, Boolean partial, StnStatusEnum statusEnum);
}
