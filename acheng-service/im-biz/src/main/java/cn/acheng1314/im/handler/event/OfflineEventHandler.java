package cn.acheng1314.im.handler.event;

import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.im.component.MessageSender;
import cn.acheng1314.im.entity.EventOfflineMessage;
import cn.acheng1314.im.entity.GroupInfo;
import cn.acheng1314.im.entity.UserInfoModel;
import cn.acheng1314.im.enums.EventTypeEnum;
import cn.acheng1314.im.handler.user.UserOnlineHandler;
import cn.acheng1314.im.message.NoticeMessage;
import cn.acheng1314.im.service.IEventOfflineMessageService;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 离线事件处理器
 */
@Service
public class OfflineEventHandler {

    @Autowired
    private UserOnlineHandler userOnlineHandler;

    @Autowired
    private IEventOfflineMessageService eventOfflineMessageService;

    @Autowired
    private MessageSender messageSender;

    /**
     * 异步群通知 发送通知
     *
     * @param userIds 推送用户id列表
     */
    @Async("taskExecutor")
    public void groupMessage(List<String> userIds, String sendId, GroupInfo groupInfo, EventTypeEnum type) {
        //查询一批用户在线状态
        List<UserInfoModel> usersStatus = userOnlineHandler.getUsersStatus(userIds);
        //在线用户批量发送通知
        messageListOnEvent(usersStatus.stream()
                .filter(UserInfoModel::getIsOnline)
                .map(UserInfoModel::getUserId)
                .collect(Collectors.toList()), sendId, groupInfo.getId(), type);

        //离线用户批量存入事件
        List<EventOfflineMessage> offLineUsers = usersStatus.stream().filter(u -> !u.getIsOnline()).map(userId -> {
            EventOfflineMessage eventOfflineMessage = new EventOfflineMessage();
            eventOfflineMessage.setId(SnowFlake.nextId() + "");
            eventOfflineMessage.setReceiver(userId.getUserId());
            eventOfflineMessage.setEventCode(type.name());
            eventOfflineMessage.setMessage(JSONObject.toJSONString(NoticeMessage.withFriend(type, sendId)));
            return eventOfflineMessage;
        }).collect(Collectors.toList());
        eventOfflineMessageService.saveBatch(offLineUsers);
    }

    /**
     * 异步单条发送通知或者记录离线事件
     *
     * @param userId 接收人
     * @param sendId 发送人
     * @param type
     */
    public void messageOnEvent(String userId, String sendId, EventTypeEnum type) {
        Boolean userStatus = userOnlineHandler.getUserStatus(userId);
        if (userStatus) {
            //发送消息通知
            messageSender.userMessageSend(userId, sendId, type);
            return;
        }
        //记录离线事件
        EventOfflineMessage eventOfflineMessage = new EventOfflineMessage();
        eventOfflineMessage.setId(SnowFlake.nextId() + "");
        eventOfflineMessage.setReceiver(userId);
        eventOfflineMessage.setEventCode(type.name());
        eventOfflineMessage.setStatus(Boolean.FALSE);
        eventOfflineMessage.setMessage(JSONObject.toJSONString(NoticeMessage.withFriend(type, sendId)));
        eventOfflineMessageService.save(eventOfflineMessage);
    }

    /**
     * 发送多条通知
     *
     * @param userIds 接收人
     * @param sendId  发送人
     * @param type
     */
    @Async
    public void messageListOnEvent(List<String> userIds, String sendId, String groupId, EventTypeEnum type) {
        messageSender.groupMessageSend(userIds, sendId, groupId, type);
    }

}
