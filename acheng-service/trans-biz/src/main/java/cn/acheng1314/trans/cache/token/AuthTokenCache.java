package cn.acheng1314.trans.cache.token;

import cn.acheng1314.trans.cache.listener.base.ListenPrefix;
import cn.acheng1314.trans.translation.common.model.params.ChannelParams;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Title: 翻译服务获取认证token的缓存类
 * @Author: X-TAN
 * @Date: 2020/4/15 17:48
 */
@Slf4j
@Service
public class AuthTokenCache {

    @Autowired
    private MicrosoftAuthTokenCache microsoftAuthTokenCache;

    @Autowired
    private AleFenAuthTokenCache aleFenAuthTokenCache;

    @Autowired
    private BaiDuAuthTokenCache baiDuAuthTokenCache;

    @Autowired
    private StringRedisTemplate redisTemplate;

    public static final ConcurrentHashMap<String, String> tokenMap = new ConcurrentHashMap<>();

    /**
     * 获取某个翻译者某个配置的token
     *
     * @param translator
     * @param channelParams
     * @param key
     * @return
     */
    public String getAuthToken(TranslatorNameEnum translator, ChannelParams channelParams, String key) {
        //先从map中获取
        //如果map中获取不到则去redis中获取
        //如果redis中也没有token值则就去登录获取一个值
        String tokenKey = RedisPrefixKey.channelTokens(translator, key);
        return Optional.ofNullable(tokenMap.get(tokenKey))
                .orElseGet(() -> Optional.ofNullable(redisTemplate.opsForValue().get(tokenKey))
                        .orElseGet(() -> getTokenRoute(translator, channelParams)));
    }


    /**
     * 如果redis中取不到，则去登录获取token
     *
     * @param translator
     * @param channelParams
     * @return
     */
    private String getTokenRoute(TranslatorNameEnum translator, ChannelParams channelParams) {
        switch (translator) {
            case MICROSOFT:
                return microsoftAuthTokenCache.login(channelParams);
            case ALEFEN:
                return aleFenAuthTokenCache.login(channelParams);
            case BAIDU:
                return baiDuAuthTokenCache.login(channelParams);
            default:
                return null;
        }
    }

    /**
     * 监听redis的token失效，同时删除本地缓存token
     *
     * @param key
     */
    @ListenPrefix("translation:channels:tokens:")
    public void tokenListen(String key) {
        tokenMap.remove(key);
        log.info("token缓存,key:{}失效了", key);
    }
}
