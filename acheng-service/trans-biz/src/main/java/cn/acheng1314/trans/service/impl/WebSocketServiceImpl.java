package cn.acheng1314.trans.service.impl;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.cache.WebSocketServerCache;
import cn.acheng1314.trans.dto.WSBindingQueryDTO;
import cn.acheng1314.trans.dto.WSBindingRemoveDTO;
import cn.acheng1314.trans.dto.WebSocketBindingAddDTO;
import cn.acheng1314.trans.entity.WebSocketBinding;
import cn.acheng1314.trans.enums.WebSocketServerEnum;
import cn.acheng1314.trans.mapper.WebSocketBindingMapper;
import cn.acheng1314.trans.service.IWebSocketBindingService;
import cn.acheng1314.trans.service.IWebSocketGroupService;
import cn.acheng1314.trans.service.IWebSocketTopicService;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service("webSocketService")
public class WebSocketServiceImpl extends ServiceImpl<WebSocketBindingMapper, WebSocketBinding> implements IWebSocketBindingService {

    @Autowired
    private IWebSocketGroupService webSocketGroupService;

    @Autowired
    private IWebSocketTopicService webSocketTopicService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private WebSocketServerCache webSocketServerCache;

    @Override
    public ResponseWrap<String> bind(WebSocketBindingAddDTO dto) {
        WebSocketBinding webSocketBinding = this.getOne(Wrappers.<WebSocketBinding>lambdaQuery()
                .eq(WebSocketBinding::getGroupCode, dto.getGroup())
                .eq(WebSocketBinding::getTopic, dto.getTopic())
                .eq(WebSocketBinding::getServerCode, dto.getServerCode()));
        if (null == webSocketBinding) {
            webSocketBinding = new WebSocketBinding();
            webSocketBinding.setGroupCode(dto.getGroup());
            webSocketBinding.setServerCode(dto.getServerCode());
            webSocketBinding.setTopic(dto.getTopic());
            webSocketBinding.setDescription(dto.getDesc());
            this.save(webSocketBinding);

            //刷新缓存
            String mapKey = dto.getGroup().concat("_").concat(dto.getTopic());
            WebSocketServerEnum serverEnum = WebSocketServerEnum.getEnum(dto.getServerCode());
            webSocketServerCache.add(mapKey, serverEnum);
            redisTemplate.opsForHash().put(RedisPrefixKey.serverKey(), mapKey, serverEnum);
            return ResponseWrap.<String>instance().ok("成功");
        }
        return ResponseWrap.<String>instance().initHttpCode(HttpStatus.BAD_REQUEST, String.format("%s_%s:%s已经存在", dto.getGroup(), dto.getTopic(), dto.getServerCode()));
    }

    @Override
    public ResponseWrap<String> unBind(WSBindingRemoveDTO dto) {
        WebSocketBinding webSocketBinding = this.getById(dto.getId());
        if (null == webSocketBinding){
            return ResponseWrap.<String>instance().ok();
        }
        boolean b = this.removeById(dto.getId());
        if (b){
            //清除缓存
            String mapKey = webSocketBinding.getGroupCode().concat("_").concat(webSocketBinding.getTopic());
            webSocketServerCache.remove(mapKey);
            redisTemplate.opsForHash().delete(RedisPrefixKey.serverKey(), mapKey);
        }
        return ResponseWrap.<String>instance().ok();
    }

    @Override
    public WebSocketBinding getByServerCode(WSBindingQueryDTO dto) {
        return this.getOne(Wrappers.<WebSocketBinding>lambdaQuery().eq(WebSocketBinding::getServerCode, dto.getServerCode()));
    }
}
