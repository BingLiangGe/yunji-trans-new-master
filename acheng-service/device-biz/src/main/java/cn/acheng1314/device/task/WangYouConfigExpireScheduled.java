package cn.acheng1314.device.task;

import cn.acheng1314.data.utils.LuaUtil;
import cn.acheng1314.device.config.RedisPrefixKey;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 网优config回收
 * 如果正在使用的配置超过 EXPIRE_COUNT 次未续约，则会进入强制回收
 */
@Component
@Slf4j
public class WangYouConfigExpireScheduled {

    //过期时间
    private static final long EXPIRE_TIME = 5 * 60 * 1000;

    //未续期次数
    private static final long EXPIRE_COUNT = 3;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private LuaUtil luaUtil;

    @Scheduled(cron = "0 0/5 * * * ?")
    public void checkExpire() {
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(RedisPrefixKey.DEVICE_WANGYOU_EX_CACHE);
        if (entries.size() == 0) return;
        //获取所有达到过期要求的key,批量回收
        List<String> collect = entries.entrySet()
                .stream()
                .filter(entry -> System.currentTimeMillis() - Long.parseLong(entry.getValue().toString()) > EXPIRE_COUNT * EXPIRE_TIME)
                .map(entry -> entry.getKey().toString())
                .collect(Collectors.toList());
        luaUtil.recoverWangYouConfig(RedisPrefixKey.DEVICE_WANGYOU_CACHE, RedisPrefixKey.DEVICE_WANGYOU_USED_CACHE, RedisPrefixKey.DEVICE_WANGYOU_EX_CACHE, collect);
    }
}
