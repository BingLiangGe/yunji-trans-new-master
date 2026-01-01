package cn.acheng1314.trans.components;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.pay.utils.StringUtils;
import com.google.common.cache.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Component
public class NettySessionServiceImpl implements INettySessionService, RemovalListener<String, Session> {

    private volatile Map<String, String> opTagSessionIdGroup;

    private volatile LoadingCache<String, Session> sessionGroup;

    private volatile LoadingCache<String, Session> screenSession;

    private volatile LoadingCache<String, String> screenTSCache;


    @PostConstruct
    public void init() {
        //创建一个高并发的session管理工具，默认支持4096个链接管理
        opTagSessionIdGroup = new ConcurrentHashMap<>(2048 * 4);
        sessionGroup = CacheBuilder.newBuilder()
                .maximumSize(2048)
//                .expireAfterWrite(10, TimeUnit.MINUTES)
                .removalListener(this)
                .build(new CacheLoader<String, Session>() {
                    @Override
                    public Session load(String key) throws Exception {
                        return null;
                    }
                });
        //创建投屏 session 管理工具
        screenSession = CacheBuilder.newBuilder()
                .maximumSize(1024)
//                .expireAfterAccess(60, TimeUnit.SECONDS)
                .build(new CacheLoader<String, Session>() {
                    @Override
                    public Session load(String s) throws Exception {
                        return null;
                    }
                });
        screenTSCache = CacheBuilder.newBuilder()
                .maximumSize(Integer.MAX_VALUE)
                .expireAfterAccess(5, TimeUnit.SECONDS)
                .expireAfterWrite(30, TimeUnit.SECONDS)
                .build(new CacheLoader<String, String>() {
                    @Override
                    public String load(String s) throws Exception {
                        return null;
                    }
                });
    }

    @Override
    public Map<String, Session> getAllSession() {
        return sessionGroup.asMap();
    }

    @Override
    public Map<String, Session> getAllScreenSession() {
        return screenSession.asMap();
    }

    @Override
    public void putTsContent(String seq, String content) {
        screenTSCache.put(seq, content);
    }

    @Override
    public String getAndRemoveTsContent(String seq) {
        return screenTSCache.getIfPresent(seq);
    }


    @Override
    public String addSessionToGroup(Session session) {
        String tag = session.channel().id().asLongText();
        sessionGroup.put(tag, session);
        return tag;
    }

    @Override
    public boolean addSessionOpTag(String sessionTag, String opTag) {
        Session session = getSessionFromGroup(sessionTag);
        //检查session不存在时，移除旧的opTagSessionIdGroup值
        if (null == session) {
            Map<String, String> opTagSessionIdGroupTmp = this.opTagSessionIdGroup;
            opTagSessionIdGroup.forEach((k, v) -> {
                if (k.equals(opTag)) {
                    opTagSessionIdGroupTmp.remove(k);
                }
            });
            opTagSessionIdGroup = opTagSessionIdGroupTmp;
            return Boolean.FALSE;
        } else {
            opTagSessionIdGroup.put(opTag, sessionTag);
        }
        return Boolean.TRUE;
    }

    @Override
    public Session getSessionFromGroup(String tag) {
        return sessionGroup.getIfPresent(tag);
    }

    @Override
    public Session getSessionFromGroupByOpTag(String opTag) {
        String sessionId = opTagSessionIdGroup.get(opTag);
        if (StringUtils.isBlank(sessionId)) {
            return null;
        }
        return sessionGroup.getIfPresent(sessionId);
    }

    @Override
    public void removeSession(String tag) {
        sessionGroup.invalidate(tag);
    }

    @Override
    public void removeOpTag(String opTag) {
        opTagSessionIdGroup.remove(opTag);
    }

    @Override
    public void removeSessionByOpTag(String opTag) {
        String removeSessionId = opTagSessionIdGroup.remove(opTag);
        sessionGroup.invalidate(removeSessionId);
    }

    @Override
    public void onRemoval(RemovalNotification<String, Session> notification) {
        String removeSessionId = notification.getKey();
        Map<String, String> opTagSessionIdGroupTmp = this.opTagSessionIdGroup;
        opTagSessionIdGroup.forEach((k, v) -> {
            if (v.equals(removeSessionId)) {
                opTagSessionIdGroupTmp.remove(k);
            }
        });
        opTagSessionIdGroup = opTagSessionIdGroupTmp;
    }

    @Override
    public void addSession(String deviceImei, Session session) {
        if (log.isDebugEnabled()) {
            log.debug("投屏码会话 session 加入到本地缓存中. imei：{}, sessionId：{}", deviceImei, session.id().asLongText());
        }
        screenSession.put(deviceImei, session);
    }

    @Override
    public Session getScreenByImei(String deviceImei) {
        if (log.isDebugEnabled()) {
            log.debug("获取投屏信息，投屏码：{}", deviceImei);
            log.debug("当前在线投屏列表：{}", screenSession.asMap().keySet().stream().collect(Collectors.toList()));
        }
        return screenSession.getIfPresent(deviceImei);
    }

    @Override
    public void removeScreenSession(String tag) {
        screenSession.invalidate(tag);
    }

}
