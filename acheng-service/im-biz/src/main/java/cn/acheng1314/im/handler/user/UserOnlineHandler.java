package cn.acheng1314.im.handler.user;

import cn.acheng1314.im.component.MessageSender;
import cn.acheng1314.im.constant.ImConstants;
import cn.acheng1314.im.entity.EventOfflineMessage;
import cn.acheng1314.im.entity.UserInfoModel;
import cn.acheng1314.im.enums.ImClientTypeEnum;
import cn.acheng1314.im.service.IEventOfflineMessageService;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户上下线处理器
 */
@Service
public class UserOnlineHandler {

    @Autowired
    private IEventOfflineMessageService eventOfflineMessageService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private MessageSender messageSender;

    /**
     * 用户上线
     *
     * @param userId     用户id
     * @param clientType 上线客户端类型
     */
    public void online(String userId, String clientType) {
        //添加用户在线的客户端类型
        redisTemplate.opsForHash().put(ImConstants.ONLINE_CLIENT_TYPE + userId, ImClientTypeEnum.getClientTypeParentEnum(clientType).name(), clientType);
        //如果在上线第二个设备之前有其他在线的设备，则不再推送消息
        if (redisTemplate.opsForHash().size(ImConstants.ONLINE_CLIENT_TYPE + userId) > 1) return;
        //修改redis用户在线状态
        redisTemplate.opsForHash().put(ImConstants.ON_OR_OFF_LINE, userId, JSONObject.toJSONString(UserInfoModel.builder()
                .isOnline(Boolean.TRUE)
                .userId(userId)
                .build()));
        //上线查询所有通知事件 离线事件
        List<EventOfflineMessage> list = eventOfflineMessageService.list(Wrappers.<EventOfflineMessage>lambdaQuery()
                .eq(EventOfflineMessage::getReceiver, userId));
        if (CollectionUtils.isEmpty(list))
            return;
        //推送通知 离线事件
        list.parallelStream().forEach(e -> {
            messageSender.baseModelSend(e.getReceiver(), e.getMessage());
            e.setStatus(Boolean.TRUE);
        });
        //修改消息状态
        eventOfflineMessageService.updateBatchById(list);
    }

    /**
     * 用户下线
     *
     * @param userId     用户id
     * @param clientType 下线客户端类型
     */
    public void offline(String userId, String clientType) {
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(ImConstants.ONLINE_CLIENT_TYPE.concat(userId));

        String parentType = ImClientTypeEnum.getClientTypeParentEnum(clientType).name();

        //删除下线的客户端标识
        if (entries.containsKey(parentType)) {
            entries.remove(parentType);
            redisTemplate.opsForHash().delete(ImConstants.ONLINE_CLIENT_TYPE.concat(userId), parentType);
        }

        // 如果 还有在线的客户端，则不修改在线状态
        if (entries.size() > 0) return;

        //修改redis用户在线状态
        redisTemplate.opsForHash().put(ImConstants.ON_OR_OFF_LINE, userId, JSONObject.toJSONString(UserInfoModel.builder()
                .isOnline(Boolean.FALSE)
                .userId(userId)
                .build()));
    }

    /**
     * 获取单个用户的在线状态
     *
     * @param userId 用户id
     * @return
     */
    public Boolean getUserStatus(String userId) {
        Object o = redisTemplate.opsForHash().get(ImConstants.ON_OR_OFF_LINE, userId);
        if (null == o) return false;
        UserInfoModel userInfoModel = JSONObject.parseObject(o.toString(), UserInfoModel.class);
        return userInfoModel.getIsOnline();
    }

    /**
     * 批量获取用户在线状态
     *
     * @param userIds 用户id列表
     * @return
     */
    public List<UserInfoModel> getUsersStatus(List<String> userIds) {
        //获取所有接受通知人员在线状态
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(ImConstants.ON_OR_OFF_LINE);
        //redis不存在 则为离线状态
        return userIds.stream().map(id -> {
            Object o = entries.get(id);
            if (null != o)
                return JSONObject.parseObject(o.toString(), UserInfoModel.class);
            return UserInfoModel.builder().isOnline(false)
                    .userId(id)
                    .build();
        }).collect(Collectors.toList());
    }
}
