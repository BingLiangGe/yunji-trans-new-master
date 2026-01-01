package cn.acheng1314.trans.websoket.v5.binary.model;

import java.io.Serializable;
import java.util.concurrent.atomic.AtomicLong;

public class BinaryTimer implements Serializable {

    public BinaryTimer() {
        startTime = System.currentTimeMillis();
        currentTime.getAndSet(startTime);
        preTime.getAndSet(startTime);
    }

    private final long startTime;

    /**
     * 当前请求的时间戳
     * 监控当前的语音输入已经持续了多长时间
     * 某些业务超过一定时间，会进行强行end，保证数据的返回可靠性
     */
    private final AtomicLong currentTime = new AtomicLong(0);

    /**
     * 当前请求的上一次请求的时间戳
     * 用于监控从上一次数据请求到当前数据请求的时间
     * 以该时间维度进行请求控制
     */
    private final AtomicLong preTime = new AtomicLong(0);


    /**
     * 保存时间
     * 每次以原子的方式覆盖时间戳，得到最新的时间
     */
    public void clock() {
        //更新上一次的请求时间,并且更新当前时间的时间戳
        this.preTime.getAndSet(this.currentTime.getAndSet(System.currentTimeMillis()));
    }

    /**
     * 从发起start请求到当前请求的持续时间（秒）
     */
    public long keepTime() {
        return (this.currentTime.get() - this.startTime) / 1000L;
    }

    /**
     * 上一次请求至当前时间的间隔（秒）
     *
     * @return
     */
    public long preToCurrentKeepTime() {
        return (System.currentTimeMillis() - this.preTime.get()) / 1000L;
    }
}
