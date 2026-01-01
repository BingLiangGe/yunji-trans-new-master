package com.yunji.dto;

import lombok.Data;

/**
 * 单聊云端历史消息查询
 * 跟据时间段查询点对点消息，每次最多返回100条；
 * 不提供分页支持，第三方需要跟据时间段来查询。
 * begintime需要早于endtime，否则会返回{"desc": "bad time", "code": 414}。
 */

@Data
public class HistorySessionMsgDto {
    String url = "https://api.netease.im/nimserver/history/querySessionMsg.action";
    String from;//String	是	发送者accid
    String to;//	String	是	接收者accid
    String begintime;    //String	是	开始时间，ms
    String endtime;//	String	是	截止时间，ms
    String limit;//	int	是	本次查询的消息条数上限(最多100条),小于等于0，或者大于100，会提示参数错误
    String reverse;//	int	否	1按时间正序排列，2按时间降序排列。其它返回参数414错误.默认是按降序排列，即时间戳最晚的消息排在最前面。
    String type;//	String	否	查询指定的多个消息类型，类型之间用","分割，不设置该参数则查询全部类型消息格式示例： 0,1,2,3
    //类型支持： 1:图片，2:语音，3:视频，4:地理位置，5:通知，6:文件，10:提示，11:Robot，100:自定义
}
