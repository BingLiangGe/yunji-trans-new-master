package cn.acheng1314.trans.websoket.direct.cache;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.websoket.v5.binary.model.BinaryRequest;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheModelV5;
import cn.acheng1314.trans.websoket.direct.callback.WyAsrCallBack;
import cn.acheng1314.trans.websoket.direct.callback.WyTtsCallBack;
import cn.acheng1314.trans.websoket.direct.core.WyPool;
import cn.acheng1314.trans.websoket.direct.core.impl.WYPoolImpl;
import cn.acheng1314.trans.websoket.direct.property.WangYouProperty;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

/**
 * 网优翻译服务缓存
 */
@Component
public class WangYouCache {

    /**
     * 网优连接池
     *
     * @param wangYouProperty
     * @return
     */
    @Bean
    public WyPool wyPool(@Qualifier("wangYouProperty") WangYouProperty wangYouProperty, @Qualifier("wyAsrCallBack") WyAsrCallBack wyAsrCallBack, @Qualifier("wyTtsCallBack") WyTtsCallBack wyTtsCallBack) {
        return new WYPoolImpl(wangYouProperty).callBackBind(wyAsrCallBack, wyTtsCallBack);
    }

    /**
     * 业务需要的基本数据
     */
    private final LoadingCache<String, BinaryRequest> wangYouBySeqMap = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(10, TimeUnit.SECONDS)
            .build(new CacheLoader<String, BinaryRequest>() {
                @Override
                public BinaryRequest load(String key) {
                    return null;
                }
            });

    /**
     * 业务需要的基本数据
     */
    private final LoadingCache<String, RequestCacheModelV5> startRequestBySeqMap = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(10, TimeUnit.SECONDS)
            .build(new CacheLoader<String, RequestCacheModelV5>() {
                @Override
                public RequestCacheModelV5 load(String key) {
                    return null;
                }
            });


    /**
     * 业务需要的基本数据
     */
    private final LoadingCache<String, ArrayList<byte[]>> queueBySeqMap = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(10, TimeUnit.SECONDS)
            .build(new CacheLoader<String, ArrayList<byte[]>>() {
                @Override
                public ArrayList<byte[]> load(String key) {
                    return new ArrayList<>();
                }
            });


    /**
     * 缓存刷新
     *
     * @param seq
     */
    public void refresh(String seq) {
        BinaryRequest ifPresent = wangYouBySeqMap.getIfPresent(seq);
        queueBySeqMap.getIfPresent(seq);
        if (null != ifPresent) {
            startRequestBySeqMap.getIfPresent(ifPresent.getSeq());
        }
    }

    /**
     * 销毁缓冲区
     *
     * @param seq
     */
    public void bytesInvalidate(String seq) {
        queueBySeqMap.invalidate(seq);
    }

    /**
     * 添加音频数据到缓冲区
     *
     * @param seq
     * @param bytes
     */
    public void addBytesToFooter(String seq, byte[] bytes) {
        ArrayList<byte[]> arrayList = queueBySeqMap.getUnchecked(seq);
        arrayList.add(bytes);
    }

    /**
     * 获取缓冲区
     *
     * @param seq
     * @return
     */
    public ArrayList<byte[]> getByteList(String seq) {
        return queueBySeqMap.getUnchecked(seq);
    }

    /**
     * 获取缓存的返回消息
     *
     * @param seq
     * @return
     */
    public RequestCacheModelV5 getRequestCacheModel(String seq) {
        return startRequestBySeqMap.getIfPresent(seq);
    }

    /**
     * 获取当前的请求类型，与请求标识
     *
     * @param seq
     * @return
     */
    public BinaryRequest getRequest(String seq) {
        return wangYouBySeqMap.getIfPresent(seq);
    }

    /**
     * 初始化请求缓存
     *
     * @param session
     * @param model
     * @param seq
     * @param action
     */
    public void startInit(Session session, Object model, String format, String seq, ActionEnum action) {
        wangYouBySeqMap.put(seq, BinaryRequest.builder(seq, format, action));
        startRequestBySeqMap.put(seq, RequestCacheModelV5.builder(session, model, System.currentTimeMillis()));
    }

    /**
     * 缓存销毁
     *
     * @param seq
     */
    public void invalidate(String seq) {
        BinaryRequest ifPresent = wangYouBySeqMap.getIfPresent(seq);
        if (null != ifPresent) startRequestBySeqMap.invalidate(ifPresent.getSeq());
        wangYouBySeqMap.invalidate(seq);
        queueBySeqMap.invalidate(seq);
    }
}
