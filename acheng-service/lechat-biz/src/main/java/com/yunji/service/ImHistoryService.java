package com.yunji.service;

import com.yunji.dto.HistoryBatchBroadCastMsgDto;
import com.yunji.dto.HistoryChatRoomMsgDto;
import com.yunji.dto.HistoryDeleteMsgDto;
import com.yunji.dto.HistorySessionMsgDto;
import com.yunji.dto.HistorySingleBroadCastMsgDto;
import com.yunji.dto.HistoryTeamMsgDto;
import com.yunji.dto.HistoryUserEventsDto;
import com.yunji.vo.ImCommonVo;

public interface ImHistoryService {


    <T> T querySessionMsg(HistorySessionMsgDto dto);//单聊云端历史消息查询

    <T> T queryTeamMsg(HistoryTeamMsgDto dto);//群聊云端历史消息查询

    <T> T queryChatroomMsg(HistoryChatRoomMsgDto dto);//聊天室云端历史消息查询

    ImCommonVo deleteHistoryMessage(HistoryDeleteMsgDto dto);//删除聊天室云端历史消息

    <T> T queryUserEvents(HistoryUserEventsDto dto);//用户登录登出事件记录查询

    <T> T queryBroadcastMsg(HistoryBatchBroadCastMsgDto dto);//批量查询广播消息

    <T> T queryBroadcastMsgById(HistorySingleBroadCastMsgDto dto);//查询单条广播消息

}
