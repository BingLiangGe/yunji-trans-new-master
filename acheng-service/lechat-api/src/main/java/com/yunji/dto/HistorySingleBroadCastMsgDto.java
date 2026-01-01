package com.yunji.dto;

import lombok.Data;

/**
 * 查询单条广播消息
 */
@Data
public class HistorySingleBroadCastMsgDto {

    String url = "https://api.netease.im/nimserver/history/queryBroadcastMsgById.action";
    String broadcastId;//	long	是	广播消息ID，应用内唯一
}
