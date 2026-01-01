package cn.acheng1314.wangyou;


import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.wangyou.callback.WangYouCallBack;
import cn.acheng1314.wangyou.model.WYMobileAuthDevice;
import cn.acheng1314.wangyou.utils.WYMobileUtil;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.RemovalNotification;
import lombok.extern.slf4j.Slf4j;

import java.security.SignatureException;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

/**
 * 网优WS管理工厂
 * 当初始化之后，需要一段时间，与网优稳定连接， 最多需要2S的稳定时间
 */
@Slf4j
public class WangYouWebSocketFactory {

    private static class SingletonHolder {
        private static final WangYouWebSocketFactory INSTANCE = new WangYouWebSocketFactory();
    }

    private WangYouWebSocketFactory() {
    }

    public static final WangYouWebSocketFactory instance() {
        return SingletonHolder.INSTANCE;
    }

    /**
     * 默认秘钥
     */
    private String apiKey = "72334b64716a3453ab15965d73c25109";

    /**
     * 默认账号
     */
    public String appId = "xo7yc6x";

    /**
     * 默认请求地址
     */
    private String host = "http://47.244.168.160:8700/ws";

    /**
     * 默认授权地址
     */
    private String authHost = "http://47.244.168.160:8802/requestToken";

    /**
     * 重启中 默认false
     */
    public boolean reloading;

    /**
     * 判断当前的工厂连接池是否有初始化
     * 默认没有初始化
     *
     * @return
     */
    public boolean socketsIsEmpty = true;

    // AsrWebSocket链接队列
    // webSocket无界队列 FIFO原则，支持并发处理
    private final ConcurrentLinkedQueue<WangYouWebSocket> wangYouWebAsrSockets = new ConcurrentLinkedQueue<>();

    // TTSWebSocket链接队列
    private final ConcurrentLinkedQueue<WangYouTTSWebSocket> wangYouWebTtsSockets = new ConcurrentLinkedQueue<>();

    // 使用中的ASR连接
    private final LoadingCache<String, WangYouWebSocket> usedAsrSockets = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(60, TimeUnit.SECONDS)
            .removalListener(this::asrRemoval)
            .build(new CacheLoader<String, WangYouWebSocket>() {
                @Override
                public WangYouWebSocket load(String key) {
                    return null;
                }
            });


    // 使用中的TTS连接
    private final LoadingCache<String, WangYouTTSWebSocket> usedTtsSockets = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(60, TimeUnit.SECONDS)
            .removalListener(this::ttsRemoval)
            .build(new CacheLoader<String, WangYouTTSWebSocket>() {
                @Override
                public WangYouTTSWebSocket load(String key) {
                    return null;
                }
            });

    /**
     * 提供给外部使用的初始化连接池方法
     */
    public void builder(String apiKey, String appId, String host, String authHost, Integer size) {
        //重启中不加载
        if (reloading) return;
        init(apiKey, appId, host, authHost, size);
    }

    /**
     * 配置变化提供的重启该配置服务
     * 重新加载该服务
     */
    public void reLoad(String apiKey, String appId, String host, String authHost, Integer size) {
        //正在重新加载
        this.reloading = true;
        //清除内存中的所有服务
        wangYouWebAsrSockets.forEach(WangYouWebSocket::close);
        wangYouWebTtsSockets.forEach(WangYouTTSWebSocket::close);
        usedAsrSockets.asMap().values().forEach(WangYouWebSocket::close);
        usedTtsSockets.asMap().values().forEach(WangYouTTSWebSocket::close);
        wangYouWebAsrSockets.clear();
        wangYouWebTtsSockets.clear();
        usedAsrSockets.invalidateAll();
        usedTtsSockets.invalidateAll();
        socketsIsEmpty = true;
        //重建服务
        init(apiKey, appId, host, authHost, size);
        //重新加载完成
        this.reloading = false;
    }

    /**
     * 创建一个新的WS连接
     *
     * @return
     */
    public WangYouWebSocket createNewWebSocket(String apiKey, String appId, String host) {
        return new WangYouWebSocket(appId, apiKey, host, initCallBack());
    }

    /**
     * 创建一个新的TTSWS连接
     *
     * @return
     */
    public WangYouTTSWebSocket createNewTTSWebSocket(String apiKey, String appId, String host) {
        return new WangYouTTSWebSocket(appId, apiKey, host, initCallBack());
    }

    /**
     * 创建token
     *
     * @param authDevice 认证信息
     * @return
     */
    public String createRequestToken(WYMobileAuthDevice authDevice) {
        try {
            return WYMobileUtil.requestToken(authDevice, appId, authHost);
        } catch (SignatureException e) {
            throw new BusinessException("创建认证信息失败", e);
        }
    }

    /**
     * 先从使用池中寻找是否有正在使用的ws，否则去使用队列获取一个新的ws
     * 获取创建好的ws服务
     *
     * @param mode
     * @return
     */
    public WangYouWebSocket getAsrWebSocket(String tag) throws BusinessException {
        if (reloading) {
            log.warn("网优-WebSocketFactory -> 重新启动中...");
            throw new BusinessException("服务繁忙");
        }
        WangYouWebSocket poll = usedAsrSockets.getIfPresent(tag);
        if (null != poll) return poll;
        poll = wangYouWebAsrSockets.poll();
        if (null == poll) throw new BusinessException("连接已满");
        usedAsrSockets.put(tag, poll);
        return poll;
    }

    /**
     * 先从使用池中寻找是否有正在使用的ws，否则去使用队列获取一个新的ws
     * 获取创建好的ws服务
     *
     * @param tag
     * @return
     */
    public WangYouTTSWebSocket getTTsWebSocket(String tag) throws BusinessException {
        if (reloading) {
            log.warn("网优-WebSocketFactory -> 重新启动中...");
            throw new BusinessException("服务繁忙");
        }
        WangYouTTSWebSocket poll = usedTtsSockets.getIfPresent(tag);
        if (null != poll) return poll;
        poll = wangYouWebTtsSockets.poll();
        if (null == poll) throw new BusinessException("连接已满");
        usedTtsSockets.put(tag, poll);
        return poll;
    }

    /**
     * 构建工厂
     */
    private void init(String apiKey, String appId, String host, String authHost, Integer size) {
        if (!socketsIsEmpty) return;
        WangYouWebSocketFactory.instance().host = host;
        WangYouWebSocketFactory.instance().appId = appId;
        WangYouWebSocketFactory.instance().apiKey = apiKey;
        WangYouWebSocketFactory.instance().authHost = authHost;
        WangYouWebSocketFactory.instance().initWebSockets(size);
        socketsIsEmpty = false;
    }

    /**
     * 项目启动完成后需要加载的websocket资源
     *
     * @param size 初始化连接个数
     */
    private void initWebSockets(Integer size) {
        if (wangYouWebAsrSockets.isEmpty() && wangYouWebTtsSockets.isEmpty()) {
            Stream.iterate(0, i -> i + 1).limit(size).parallel().forEach(i -> {
                WangYouWebSocket webSocket = createNewWebSocket(apiKey, appId, host);
                wangYouWebAsrSockets.add(webSocket);
            });
            Stream.iterate(0, i -> i + 1).limit(size).parallel().forEach(i -> {
                WangYouTTSWebSocket ttsWebSocket = createNewTTSWebSocket(apiKey, appId, host);
                wangYouWebTtsSockets.add(ttsWebSocket);
            });
        }
    }

    /**
     * 事件监听回调
     *
     * @return
     */
    private WangYouCallBack initCallBack() {
        return new WangYouCallBack() {
            @Override
            public void asrResult(String seqTag, Boolean isEnd) {
                if (isEnd) {
                    usedAsrSockets.invalidate(seqTag);
                }
            }

            @Override
            public void asrError(String seqTag) {
                usedAsrSockets.invalidate(seqTag);
            }

            @Override
            public void ttsResult(String seqTag) {
                usedTtsSockets.invalidate(seqTag);
            }

            @Override
            public void ttsError(String seqTag) {
                usedTtsSockets.invalidate(seqTag);
            }
        };
    }

    private void asrRemoval(RemovalNotification<String, WangYouWebSocket> notification) {
        WangYouWebSocket value = notification.getValue();
        value.rest();
        wangYouWebAsrSockets.offer(value);
        log.info("ASR -> tag:{}失效, 当前连接池容量为：{}", notification.getKey(), wangYouWebAsrSockets.size());
    }

    private void ttsRemoval(RemovalNotification<String, WangYouTTSWebSocket> notification) {
        WangYouTTSWebSocket value = notification.getValue();
        value.rest();
        wangYouWebTtsSockets.offer(value);
        log.info("TTS -> tag:{}失效, 当前连接池容量为：{}", notification.getKey(), wangYouWebTtsSockets.size());
    }
}

