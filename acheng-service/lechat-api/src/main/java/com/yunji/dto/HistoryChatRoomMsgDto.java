package com.yunji.dto;

import lombok.Data;

/**
 * 聊天室云端历史消息查询
 * 1.此接口有频控限制，每分钟可调用不超过1200次
 */
@Data
public class HistoryChatRoomMsgDto {

    String url = "https://api.netease.im/nimserver/history/queryChatroomMsg.action";

    String roomid;//	long	是	聊天室id
    String accid;//	String	是	用户账号
    String timetag;//	long	是	查询的时间戳锚点，13位。reverse=1时timetag为起始时间戳，reverse=2时timetag为终止时间戳
    String limit;//	int	是	本次查询的消息条数上限(最多200条),小于等于0，或者大于200，会提示参数错误
    String reverse;//	int	否	1按时间正序排列，2按时间降序排列。其它返回参数414错误。默认是2按时间降序排列
    String type;//	String	否	查询指定的多个消息类型，类型之间用","分割，不设置该参数则查询全部类型消息。
    //格式示例： 0,1,2,3
    //支持的消息类型：0:文本，1:图片，2:语音，3:视频，4:地理位置，5:通知，6:文件，10:提示，11:智能机器人消息，100:自定义消息。用英文逗号分隔。
}
