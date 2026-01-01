package cn.acheng1314.trans.cache;

import cn.acheng1314.trans.translation.common.constants.RedisPackagePrefixKey;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Set;

@Component
public class IpRecordCache {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    //清除在线缓存
    public void init(){
        Set<String> countryKeys = redisTemplate.keys(RedisPackagePrefixKey.COUNTRY.concat("*"));
        if (!CollectionUtils.isEmpty(countryKeys)){
            redisTemplate.delete(countryKeys);
        }
        Set<String> cityKeys = redisTemplate.keys(RedisPackagePrefixKey.CITY.concat("*"));
        if (!CollectionUtils.isEmpty(cityKeys)) {
            redisTemplate.delete(cityKeys);
        }
    }
}
