package cn.acheng1314.im.enums;

import acheng1314.cn.exceptions.ValidFailedException;
import lombok.Getter;

@Getter
public enum EventTypeEnum {

    FRIEND_APPLY("好友申请"),
    GROUP_APPLY("群聊申请"),
    INVITE_GROUP_APPLY("被邀请加入群聊通知"),
    BLACK_LIST("拉入黑名单"),
    GROUP_DISSOLUTION("群聊解散"),
    GROUP_OUT("移出群聊"),
    SEND_GROUP_MESSAGE("发送群聊消息"),
    SEND_FRIEND_MESSAGE("发送好友消息"),
    OUT_GROUP_MESSAGE("退出群聊");


    private final String describe;

    EventTypeEnum(String describe) {
        this.describe = describe;
    }

    public static EventTypeEnum getEnum(String eventType) {
        for (EventTypeEnum value : EventTypeEnum.values()) {
            if (value.name().equalsIgnoreCase(eventType)) return value;
        }
        throw new ValidFailedException("事件类型错误，无法识别的事件类型：" + eventType);
    }
}
