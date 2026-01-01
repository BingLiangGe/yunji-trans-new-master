package com.yunji.dto;

import lombok.Data;

/**
 * 删除聊天室的云端历史消息
 */
@Data
public class HistoryDeleteMsgDto {

    String url = "https://api.netease.im/nimserver/chatroom/deleteHistoryMessage.action";
    String roomid;//	long	是	聊天室id
    String fromAcc;//	String	是	消息发送者的accid
    String msgTimetag;//	long	是	消息的时间戳，单位毫秒，应该拿到原始消息中的时间戳为参数

}
