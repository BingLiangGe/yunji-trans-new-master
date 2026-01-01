package cn.acheng1314.trans.cache.listener.base;

/**
 * @Title: redis key失效监听事件
 * @Author: X-TAN
 * @Date: 2020/3/16
 */
public interface RedisMessageListener {

    /**
     * 过期key
     */
    String getExpiredKey();

    /**
     * 失效处理
     */
    void onMessage();
}
