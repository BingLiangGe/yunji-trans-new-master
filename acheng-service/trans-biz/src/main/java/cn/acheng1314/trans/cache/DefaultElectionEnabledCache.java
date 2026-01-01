package cn.acheng1314.trans.cache;

import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * @Title: 语种指定默认翻译通道开关缓存类
 * @Author: X-TAN
 * @Date: 2020/5/27 20:20
 */
@Component
public class DefaultElectionEnabledCache {

    private Boolean defaultElectionEnabled;


    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    public void init() {
        //如果不存在语种指定默认翻译通道开关，则设置开关为开启
        String val = stringRedisTemplate.opsForValue().get(RedisPrefixKey.defaultElectionEnabledKey());

        //借用缓存作为记忆存储，重启程序时进行重新加载
        defaultElectionEnabled = Boolean.parseBoolean(val);

        //如果缓存也不存在，则默认设置为启用
        if (StringUtils.isBlank(val)) {
            stringRedisTemplate.opsForValue().set(RedisPrefixKey.defaultElectionEnabledKey(), Boolean.FALSE.toString());
            defaultElectionEnabled = Boolean.FALSE;
        }
    }

    /**
     * 获取状态
     *
     * @return
     */
    public Boolean enabled() {
        return defaultElectionEnabled;
    }

    /**
     * 变更状态
     *
     * @return
     */
    public synchronized Boolean change(Boolean enabled) {
        //如果传入状态与现有状态一致，不做任何处理
        if (defaultElectionEnabled.equals(enabled)) return enabled;
        defaultElectionEnabled = enabled;
        stringRedisTemplate.opsForValue().set(RedisPrefixKey.defaultElectionEnabledKey(), defaultElectionEnabled.toString());
        return defaultElectionEnabled;
    }
}
