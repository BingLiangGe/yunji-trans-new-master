package cn.acheng1314.trans.cache;

import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.trans.entity.WebSocketBinding;
import cn.acheng1314.trans.enums.WebSocketServerEnum;
import cn.acheng1314.trans.service.IWebSocketBindingService;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 服务缓存
 */
@Component
public class WebSocketServerCache {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private IWebSocketBindingService webSocketBindingService;

    /**
     *  服务类型枚举对应group_topic的内存缓存
     */
    private static final ConcurrentHashMap<String, WebSocketServerEnum> serverKeyMap = new ConcurrentHashMap<>();

    public void init(){
        //从数据库中加载数据并存入redis
        List<WebSocketBinding> webSocketBindings = webSocketBindingService.list();

        Map<String, String> serverData = webSocketBindings.stream()
                .collect(Collectors.toMap(webSocketBinding -> webSocketBinding.getGroupCode().concat("_").concat(webSocketBinding.getTopic()), webSocketBinding ->WebSocketServerEnum.getEnum(webSocketBinding.getServerCode()).name()));

        redisTemplate.opsForHash().putAll(RedisPrefixKey.serverKey(), serverData);
   }


    /**
     * 获取服务类型枚举对应数据库group_topic
     *
     * @return
     */
    public Map<String, WebSocketServerEnum> enumEntityMap() {
        if (CollectionUtils.isEmpty(serverKeyMap)){
            Map<Object, Object> entries = redisTemplate.opsForHash().entries(RedisPrefixKey.serverKey());
            if (entries.size() > 0) {
                entries.forEach((k, v) -> serverKeyMap.put(k.toString(), WebSocketServerEnum.getEnum(v.toString())));
                return serverKeyMap;
            }
        }
        return serverKeyMap;
    }

    public String getServer(WebSocketServerEnum serverEnum){
        for (Map.Entry<String, WebSocketServerEnum> entry : serverKeyMap.entrySet()) {
            if (serverEnum.equals(entry.getValue())) {
                return entry.getKey();
            }
        }
        return null;
    }

    public void remove(String key){
        serverKeyMap.remove(key);
    }

    public void add(String key, WebSocketServerEnum value){
        serverKeyMap.put(key, value);
    }

}
