package cn.acheng1314.trans.service;

import java.util.List;

/**
 * asr翻译的第二版实现
 */
public interface IAsrWrapService {

    void clear(String sessionId);

    void ready(String sessionId);

    List<byte[]> get(String sessionId);

    void put(String sessionId, byte[] data);

    /**
     * 将分段的pcm数据组装成一段完整的byte数组
     *
     * @param sessionId
     * @return
     */
    byte[] readData(String sessionId);
}
