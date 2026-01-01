package cn.acheng1314.natives.listener;

/**
 * opus编码监听
 *
 * @author cheng
 */
public interface OpusListener {
    /**
     * 开始
     */
    void start();

    /**
     * 处理中，同步编码结果
     *
     * @param bytes
     */
    void doing(byte[] bytes);

    /**
     * 处理结束
     */
    void end();
}
