package cn.acheng1314.trans.websoket.direct.core.abstracts;

import acheng1314.cn.exceptions.BusinessException;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.RemovalNotification;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;


/**
 * 抽象的链接池控制器
 */
@Slf4j
public abstract class AbstractWsPool<T extends AbstractClient> {
    private final Integer corePoolSize; // 程序正常运行的核心连接数
    private final Integer maximumPoolSize; // 程序所支持的最大连接数
    private final Executor executor = Executors.newSingleThreadExecutor();

    public AbstractWsPool(Integer corePoolSize, Integer maximumPoolSize, Long keepAliveTime, TimeUnit unit) {
        this.corePoolSize = corePoolSize;
        this.maximumPoolSize = maximumPoolSize;
        this.pool = new ConcurrentLinkedQueue<>();
        this.inUseWs = CacheBuilder.newBuilder()
                .maximumSize(Integer.MAX_VALUE)
                .expireAfterAccess(keepAliveTime, unit)
                .removalListener(this::removeListener).build(new CacheLoader<String, T>() {
                    @Override
                    public T load(@NotNull String key) {
                        return null;
                    }
                });
    }

    private final AtomicInteger count = new AtomicInteger(0);

    private final Queue<T> pool;

    //加锁标记
    private final AtomicBoolean expansionWsLock = new AtomicBoolean(false);
    private final AtomicBoolean destroyExpansionWsLock = new AtomicBoolean(false);

    /**
     * 每次扩容的数量
     * 每次触发扩容，将会新增expansionNum连接
     */
    private final int expansionNum = 10;

    /**
     * 扩容的最低触发阈值
     * 在count < maximumPoolSize的有界范围内，连接池低于该值将会扩容expansionNum个连接
     */
    private final int minThreshold = 20;

    private final LoadingCache<String, T> inUseWs;

    private Integer workerCountOf() {
        return this.count.get();
    }

    protected Long prestartAllCoreWs() {
        long n = 0;
        while (addWs(true))
            n++;
        return n;
    }

    protected Boolean isUse(String seq) {
        return null != inUseWs.getIfPresent(seq);
    }


    /**
     * 添加链接
     */
    private Boolean addWs(Boolean isCore) {
        //是核心链接，且满足添加核心链接的情况下，创建核心链接
        if (isCore) {
            if (workerCountOf() < corePoolSize && pool.offer(initWs())) {
                this.count.incrementAndGet();
                return true;
            } else return false;
        }
        //不是核心链接，直接添加
        if (pool.offer(initWs())) {
            this.count.incrementAndGet();
            return true;
        } else return false;
    }

    /**
     * 具体的链接实现
     */
    public abstract T initWs();

    /**
     * 监听超时回调
     */
    void removeListener(RemovalNotification<String, T> notification) {
        if (null != notification.getValue()) {
            pool.offer(notification.getValue());
            log.info("网优 -> seq = {}，使用链接结束，当前可用链接{}", notification.getKey(), pool.size());
            return;
        }
        pool.offer(initWs());
        log.info("网优 -> 创建链接，可用链接{}", pool.size());
    }

    /**
     * 绑定链接，存入锁定区间，有锁定直接返回锁定结果
     */
    protected T bind(String seq) {
        T ifPresent = inUseWs.getIfPresent(seq);
        if (null != ifPresent) return ifPresent;
        // 当前可使用连接数量低于或者等于阈值
        // 并且在不超过最大工作连接数时，扩展expansionNum个连接
        executor.execute(this::expansionWs);
        T value = pool.poll();
        if (null != value) {
            inUseWs.put(seq, value);
            return value;
        }
        throw new BusinessException("服务暂时不可用");
    }

    /**
     * 释放连接，回归链接池
     */
    public void release(String seq) {
        T ws = inUseWs.getIfPresent(seq);
        if (null != ws) inUseWs.invalidate(seq);
        destroyExpansionWs();
    }

    /***
     * 添加扩展连接
     */
    private void expansionWs() {
        // 可用连接已经小于等于最小连接阈值
        // 并且在有界范围中，可以支持扩容
        if (minThreshold >= pool.size() && maximumPoolSize > workerCountOf()) {

            //如果加锁不成功则直接返回
            if (!expansionWsLock.compareAndSet(false, true)) return;
            //扩容
            long num = expansionNum;
            while (num-- > 0) addWs(false);

            //释放锁
            expansionWsLock.set(false);
            log.info("网优 -> 添加扩展连接结束 -> 本次添加连接数：{}，核心线程最大边界：{}，连接池最大边界：{}，当前连接池总量：{}，当前可使用的连接总量：{}", this.expansionNum, this.corePoolSize, this.maximumPoolSize, workerCountOf(), this.pool.size());
        }
    }

    /**
     * 销毁多余的扩展连接
     */
    private void destroyExpansionWs() {
        // 存在扩容连接
        // 并且在有destroyRate倍阈值的情况下才能进行回收，不会导致短时间内立马扩容。
        /**
         * 回收扩展连接时的比例
         * pool.size > minThreshold * destroyRate 则会触发回收机制
         * 如果当前可使用的连接数 大于 destroyRate * minThreshold
         */
        int destroyRate = 2;
        if (workerCountOf() > corePoolSize && pool.size() > minThreshold * destroyRate) {

            //如果正在扩容，取消销毁机制
            if (expansionWsLock.get()) return;

            //如果加锁不成功则直接返回
            if (!destroyExpansionWsLock.compareAndSet(false, true)) return;

            //销毁
            long num = expansionNum;
            while (num-- > 0) pool.remove().close();

            //释放锁
            destroyExpansionWsLock.set(false);

            log.info("网优 -> 销毁扩展连接结束 -> 本次销毁连接数：{}，核心线程最大边界：{}，连接池最大边界：{}，当前连接池总量：{}，当前可使用的连接总量：{}", this.expansionNum, this.corePoolSize, this.maximumPoolSize, workerCountOf(), this.pool.size());
        }
    }
}