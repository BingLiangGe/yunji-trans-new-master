package cn.acheng1314.trans.cache;

import cn.acheng1314.trans.entity.TransSystemCode;
import cn.acheng1314.trans.service.ITransSystemCodeService;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class SystemCodeCache {

    @Autowired
    private ITransSystemCodeService transSystemCodeService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    public void init(){
        redisTemplate.delete(RedisPrefixKey.systemCodeNameKey());
        cacheSystemName();
    }

    private void cacheSystemName(){
        List<TransSystemCode> list = transSystemCodeService.list();
        if (CollectionUtils.isEmpty(list)){
            return;
        }
        Map<Integer, String> map = list.stream().collect(Collectors.toMap(TransSystemCode::getId, TransSystemCode::getName));

        redisTemplate.opsForHash().putAll(RedisPrefixKey.systemCodeNameKey(), map);
    }

    public String getSystemName(List<Object> systemIds){
        List<Object> objects = redisTemplate.opsForHash().multiGet(RedisPrefixKey.systemCodeNameKey(), systemIds);
        return listCoverString(objects);
    }

    private String listCoverString(List<Object> names){
        String typeName = "";
        for (int i = 0; i < names.size(); i++) {
            if (i == 0) {
                typeName = names.get(i).toString();
                continue;
            }
            typeName = typeName.concat(",").concat(names.get(i).toString());
        }
        return typeName;
    }
}
