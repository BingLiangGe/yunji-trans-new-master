package cn.acheng1314.trans.websoket.v5.component;

import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.pay.utils.StringUtils;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.RemovalNotification;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class RequestCacheComponentV5 {

    private final LoadingCache<String, RequestCacheModelV5> cache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(15, TimeUnit.SECONDS)
            .removalListener(this::removalListener)
            .build(new CacheLoader<String, RequestCacheModelV5>() {
                @Override
                public RequestCacheModelV5 load(String key) {
                    return null;
                }
            });

    /**
     * 失效通知
     *
     * @param notification
     */
    private void removalListener(RemovalNotification<String, RequestCacheModelV5> notification) {
        log.info("seq:{},v5cache回收", notification.getKey());
    }

    /**
     * 添加缓存
     *
     * @param seq
     * @param model
     */
    public void putModel(String seq, RequestCacheModelV5 model) {
        if (null != cache.getIfPresent(seq)) throw new BusinessException("seq已存在，请更换seq重新尝试");
        cache.put(seq, model);
    }

    /**
     * 更新缓存model
     *
     * @param seq
     * @param model
     */
    public void updateModel(String seq, RequestCacheModelV5 model) {
        cache.put(seq, model);
    }

    /**
     * 是否是v5版本请求
     *
     * @param seq
     * @return
     */
    public boolean isV5Request(String seq) {
        return null != cache.getIfPresent(seq);
    }

    /**
     * 刷新缓存
     *
     * @param seq
     */
    public void refresh(String seq) {
        cache.getIfPresent(seq);
    }

    /**
     * 获取缓存中的对象
     */
    public RequestCacheModelV5 getCacheIfPresent(String seq) {
        if (StringUtils.isEmpty(seq)) {
            return null;
        }
        return cache.getIfPresent(seq);
    }

    /**
     * 获取缓存中的对象
     */
    public void invalidate(String seq) {
        cache.invalidate(seq);
    }

    public boolean isActivity(String seq) {
        try {
            return cache.getIfPresent(seq).getSession().isActive();
        } catch (NullPointerException e) {
            log.info("seq链接失效,seq:{}", seq);
        }
        return false;
    }
}
