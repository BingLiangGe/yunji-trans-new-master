package cn.acheng1314.im.handler.message;

import cn.acheng1314.im.component.MessageSender;
import cn.acheng1314.im.entity.GroupChatMessage;
import cn.acheng1314.im.entity.GroupInfo;
import cn.acheng1314.im.entity.UserGroupShip;
import cn.acheng1314.im.entity.UserInfoModel;
import cn.acheng1314.im.enums.UserGroupStatusEnum;
import cn.acheng1314.im.handler.user.UserOnlineHandler;
import cn.acheng1314.im.service.IGroupChatMessageService;
import cn.acheng1314.im.service.IGroupInfoService;
import cn.acheng1314.im.service.IUserGroupShipService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 群聊天消息处理器
 */
@Slf4j
@Service
public class GroupMessageHandler {

    @Autowired
    private MessageSender messageSender;

    @Autowired
    private IUserGroupShipService userGroupShipService;

    @Autowired
    private IGroupInfoService groupInfoService;

    @Autowired
    private UserOnlineHandler userOnlineHandler;

    @Autowired
    private IGroupChatMessageService groupChatMessageService;

    /**
     * 群聊天消息处理
     *
     * @param sender  发送消息的用户id
     * @param groupId 群id
     * @param message 消息体
     */
    public void handler(String sender, String groupId, String message) {

        //群聊是否存在
        GroupInfo groupInfo = groupInfoService.getById(groupId);
        if (null == groupInfo) {
            //TODO 推送群聊已解散的消息
            return;
        }

        //用户是否是群成员，拥有发言权
        UserGroupShip ship = userGroupShipService.getShip(sender, groupId);
        if (null == ship) {
            //TODO 推送已被逐出群聊的消息
            return;
        }

        //发送消息时间
        LocalDateTime time = LocalDateTime.now();

        //保存群聊记录
        groupChatMessageService.save(GroupChatMessage.builder(message, sender, groupId, time));

        //获取未屏蔽群消息的所有群用户id
        List<String> userIds = userGroupShipService.getGroupShips(groupId)
                .stream()
                .filter(userGroupShip -> !UserGroupStatusEnum.SHIELD.getStatus().equals(ship.getStatus()))
                .map(UserGroupShip::getUserId)
                .collect(Collectors.toList());

        //查询群下面所有在线的用户
        List<String> onlineUserIds = userOnlineHandler.getUsersStatus(userIds)
                .stream()
                .filter(UserInfoModel::getIsOnline)
                .map(UserInfoModel::getUserId)
                .collect(Collectors.toList());

        messageSender.chatMessageSend(onlineUserIds, sender, groupId, message, time);
    }
}
