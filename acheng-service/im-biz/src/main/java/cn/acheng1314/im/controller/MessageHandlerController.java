package cn.acheng1314.im.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.im.dto.ImMessageInfoDTO;
import cn.acheng1314.im.enums.EventTypeEnum;
import cn.acheng1314.im.handler.message.FriendMessageHandler;
import cn.acheng1314.im.handler.message.GroupMessageHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 消息处理控制器
 */
@RestController
@RequestMapping("/message")
public class MessageHandlerController {

    @Autowired
    private FriendMessageHandler friendMessageHandlerService;

    @Autowired
    private GroupMessageHandler groupMessageHandlerService;

    /**
     * 消息处理器
     *
     * @return
     */
    @PostMapping("/handler")
    public ResponseWrap<Void> handler(@RequestBody @Validated ImMessageInfoDTO dto) {
        EventTypeEnum eventType = EventTypeEnum.getEnum(dto.getEvent());
        //好友消息
        if (EventTypeEnum.SEND_FRIEND_MESSAGE.equals(eventType)) {
            friendMessageHandlerService.handler(dto.getSender(), dto.getReceiver(), dto.getMessage());
        }

        //群聊消息
        if (EventTypeEnum.SEND_GROUP_MESSAGE.equals(eventType)) {
            groupMessageHandlerService.handler(dto.getSender(), dto.getReceiver(), dto.getMessage());
        }
        return ResponseWrap.<Void>instance().ok();
    }
}
