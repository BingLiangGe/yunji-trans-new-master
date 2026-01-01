package com.yunji.dto;

import lombok.Data;

/**
 * 批量查询广播消息
 */
@Data
public class HistoryBatchBroadCastMsgDto {

    String url = "https://api.netease.im/nimserver/history/queryBroadcastMsg.action";

    String broadcastId; //	long	否	查询的起始ID，0表示查询最近的limit条。默认0。
    String limit;//	int	否	查询的条数，最大100。默认100。
    String type;//	long	否	查询的类型，1表示所有，2表示查询存离线的，3表示查询不存离线的。默认1。
}
