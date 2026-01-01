package cn.acheng1314.yunji.core

import com.google.common.cache.*
import org.slf4j.LoggerFactory
import java.util.*
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * 抽象的ws链接池
 *
 * @param keepAliveTime   保活时间，单位 秒
 * @param corePoolSize    核心链接数
 * @param maximumPoolSize 最大连接数
 */
abstract class AbstractWsPool<T : AbstractWsClient> : RemovalListener<String, T> {

    private val log = LoggerFactory.getLogger(this::class.java)

    /**
     * 核心任务池
     */
    private val corePool: Queue<T?> = ConcurrentLinkedQueue<T>()

    /**
     * 扩展任务池
     */
    private val exPool: Queue<T?> = ConcurrentLinkedQueue<T>()
    private val count = AtomicInteger(0)

    private val inUseWs: LoadingCache<String, T?>

    private var keepAliveTime: Long? = null
    private var corePoolSize: Int? = null
    private var maximumPoolSize: Int? = null


    constructor(keepAliveTime: Long, corePoolSize: Int, maximumPoolSize: Int) {
        this.keepAliveTime = keepAliveTime
        this.corePoolSize = corePoolSize
        this.maximumPoolSize = maximumPoolSize
        inUseWs = CacheBuilder.newBuilder()
                .maximumSize(Int.MAX_VALUE.toLong())
                .expireAfterAccess(keepAliveTime, TimeUnit.SECONDS)
                .removalListener(this)
                .build(object : CacheLoader<String, T?>() {
                    override fun load(key: String): T? {
                        return null
                    }
                })
    }


    open fun addWs(isCore: Boolean): Boolean {
        if (isCore) {
            if (count.get() < corePoolSize!! && corePool.offer(initWs(true))) {
                count.incrementAndGet()
                return true
            }
        } else {
            if (count.get() < maximumPoolSize!! && exPool.offer(initWs(false))) {
                count.incrementAndGet()
                return true
            }
        }
        return false
    }

    /**
     * 准备所有的链接
     *
     * @return
     */
    protected open fun prestartAllCoreWs(): Int {
        var n = 0
        while (addWs(true)) {
            n++
        }
        return n
    }

    open fun workerCountOf(): Int {
        return count.get()
    }

    abstract fun initWs(isCore: Boolean): T

    override fun onRemoval(notification: RemovalNotification<String?, T>) {
        log.info("ws链接池 -> 链接使用超时，被动回收{}", notification.key)
        val ws = notification.value
        if (null != ws) {
            if (ws.getIsCore()) {
                corePool.offer(ws)
            } else {
                exPool.offer(ws)
            }
        }
    }

    /**
     * 根据seq提供绑定的链接
     *
     * @param seq
     * @return
     */
    open fun bind(seq: String): T? {
        var ws = inUseWs.getIfPresent(seq)
        if (null != ws) {
            return ws
        }
        ws = corePool.poll()
        if (null != ws) {
            inUseWs.put(seq, ws)
            return ws
        }
        ws = exPool.poll()
        if (null != ws) {
            inUseWs.put(seq, ws)
            return ws
        }
        ws = initWs(false)
        if (null != ws) {
            inUseWs.put(seq, ws)
            return ws
        }
        return null
    }

    /**
     * 释放链接
     *
     * @param seq
     */
    open fun release(seq: String) {
        val ws = inUseWs.getIfPresent(seq)
        if (null != ws) {
            if (ws.getIsCore()) {
                corePool.offer(ws)
            } else {
                exPool.offer(ws)
            }
        }
    }

}