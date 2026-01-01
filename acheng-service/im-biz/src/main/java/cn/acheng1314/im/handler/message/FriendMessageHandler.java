package cn.acheng1314.im.handler.message;

import cn.acheng1314.im.component.MessageSender;
import cn.acheng1314.im.entity.EventOfflineMessage;
import cn.acheng1314.im.entity.FriendChatMessage;
import cn.acheng1314.im.entity.UserFriendShip;
import cn.acheng1314.im.enums.EventTypeEnum;
import cn.acheng1314.im.handler.user.UserOnlineHandler;
import cn.acheng1314.im.message.ChatMessage;
import cn.acheng1314.im.service.IEventOfflineMessageService;
import cn.acheng1314.im.service.IFriendChatMessageService;
import cn.acheng1314.im.service.IUserFriendShipService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 好友聊天消息处理器
 */
@Slf4j
@Service
public class FriendMessageHandler {

    @Autowired
    private MessageSender messageSender;

    @Autowired
    private UserOnlineHandler userOnlineHandler;

    @Autowired
    private IEventOfflineMessageService eventOfflineMessageService;

    @Autowired
    private IFriendChatMessageService friendChatMessageService;

    /**
     * 好友聊天消息处理
     *
     * @param sender   发送消息的用户id
     * @param receiver 接受消息的用户id
     * @param message  消息体
     */
    public void handler(String sender, String receiver, String message) {

        //定义服务器接收到消息的时间
        LocalDateTime time = LocalDateTime.now();

        // 记录该消息进入聊天记录中
        friendChatMessageService.save(FriendChatMessage.builder(message, receiver, sender, time));

        //用户在线，如果在线直接给他推送消息
        if (userOnlineHandler.getUserStatus(receiver)) {
            messageSender.chatMessageSend(sender, receiver, message, time);
            return;
        }

        //用户不在线，记录为离线事件消息
        eventOfflineMessageService.save(EventOfflineMessage.builder(ChatMessage.withFriend(EventTypeEnum.SEND_FRIEND_MESSAGE, sender, message, time), receiver));
    }
}
