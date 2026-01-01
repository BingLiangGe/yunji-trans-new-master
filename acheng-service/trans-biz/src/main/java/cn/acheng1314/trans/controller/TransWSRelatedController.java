package cn.acheng1314.trans.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.pay.utils.StringUtils;
import cn.acheng1314.trans.components.INettySessionService;
import cn.acheng1314.trans.dto.TransWSRelatedOnlineDTO;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ws拓展
 */
@RestController
@RequestMapping("trans/ws/related")
public class TransWSRelatedController {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private INettySessionService nettySessionService;

    /**
     * 查看设备是否在线
     *
     * @param transWSRelatedOnlineDTO
     * @return
     */
    @SneakyThrows
    @PostMapping("checkOnline")
    public ResponseWrap<Boolean> checkOnline(@RequestBody TransWSRelatedOnlineDTO transWSRelatedOnlineDTO) {
        String sessionId = (String) redisTemplate.opsForHash().get(RedisPrefixKey.sessionMapKey(), transWSRelatedOnlineDTO.getDeviceTag());
        if (StringUtils.isBlank(sessionId)) {
            return ResponseWrap.<Boolean>instance().ok(false);
        }
        Session session = nettySessionService.getSessionFromGroup(sessionId);
        if (session == null || !session.isActive()) {
            return ResponseWrap.<Boolean>instance().ok(false);
        }
        return ResponseWrap.<Boolean>instance().ok(true);
    }
}
