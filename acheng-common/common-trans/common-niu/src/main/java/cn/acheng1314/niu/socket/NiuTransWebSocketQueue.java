package cn.acheng1314.niu.socket;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Stream;

/**
 * @Title: 小牛WS翻译服务队列类
 * @Author: X-TAN
 * @Date: 2020/6/16 15:45
 */
@Slf4j
public enum NiuTransWebSocketQueue {

    /**
     * 枚举单例，让JVM来帮我们保证线程安全和单一实例的问题
     */
    INSTANCE;

    //需要创建多少个webSocket连接
    private static final int webSocketsLimit = 100;

    //webSocket无界队列 FIFO原则，支持并发处理
    private final ConcurrentLinkedQueue<NiuTransWebSocket> niuTransWebSockets = new ConcurrentLinkedQueue<>();

    /**
     * 因为NiuTransWebSocket实例本身支持多消息推送。
     * 无需强制限制第一次提供ws地址时，新增ws实例时的顺序。
     * 使用并行流快速实现实例创建。
     * 使用同步锁，防止第一次请求过来的时候出现并发，导致添加100 * 并发数（个）ws服务。
     *
     * @param host
     */
    private synchronized void initWebSockets(String host) {
        //可能存在同步等待的额外请求，因此该方法内部也需要进行判断，是否为空
        if (niuTransWebSockets.isEmpty()) {
            Stream.iterate(0, i -> i++).limit(webSocketsLimit).parallel().forEach(i -> niuTransWebSockets.add(new NiuTransWebSocket(host)));
        }
    }

    /**
     * 在获取完头部WS服务后，立马添加进入队列末尾
     *
     * @param host
     * @return
     */
    public NiuTransWebSocket getWebSocket(String host) {
        //如果是第一次请求，则初始化ws服务
        if (niuTransWebSockets.isEmpty()) {
            initWebSockets(host);
        }
        NiuTransWebSocket niuTransWebSocket = niuTransWebSockets.poll();
        niuTransWebSockets.offer(niuTransWebSocket);
        return niuTransWebSocket;
    }
}
