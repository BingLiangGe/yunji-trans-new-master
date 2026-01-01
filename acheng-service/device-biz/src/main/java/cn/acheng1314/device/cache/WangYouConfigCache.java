package cn.acheng1314.device.cache;

import cn.acheng1314.device.config.RedisPrefixKey;
import cn.acheng1314.device.entity.DeviceWangYouConfig;
import cn.acheng1314.device.mapper.DeviceWangYouConfigMapper;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class WangYouConfigCache {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private DeviceWangYouConfigMapper deviceWangYouConfigMapper;

    /**
     * 初始化网优token缓存至redis
     */
    public void initConfig() {
        //如果已经初始化，则直接返回
         if (Boolean.TRUE.equals(redisTemplate.hasKey(RedisPrefixKey.DEVICE_WANGYOU_CACHE))) return;
        List<DeviceWangYouConfig> configs = deviceWangYouConfigMapper.selectList(Wrappers.lambdaQuery());
        if (CollectionUtils.isEmpty(configs)) return;
        List<String> collect = configs.stream().map(JSONObject::toJSONString).collect(Collectors.toList());
        redisTemplate.opsForList().leftPushAll(RedisPrefixKey.DEVICE_WANGYOU_CACHE, collect);
    }

}
