package cn.acheng1314.trans.websoket.direct.component;

import cn.acheng1314.netty.pojo.Session;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import org.springframework.stereotype.Component;

import javax.validation.constraints.NotNull;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Component
public class SeqAndSessionIdComponent {

    private final LoadingCache<String, String> map = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(30, TimeUnit.SECONDS)
            .build(new CacheLoader<String, String>() {
                @Override
                public String load(@NotNull String key) {
                    return null;
                }
            });

    public void setSeq(String sessionId, String seq) {
        map.put(sessionId, seq);
    }

    public String getSeq(String sessionId) {
        return map.getIfPresent(sessionId);
    }

    public void destroy(String sessionId) {
        map.invalidate(sessionId);
    }

}
