package com.yunji.dto;

import java.util.HashMap;
import java.util.Map;

import lombok.Data;

/**
 * 获取群组已读消息的已读详情信息
 * 获取群组已读消息的已读详情信息
 */
@Data
public class AdvanceGroupMarkReadInfoDto {

    String url = " https://api.netease.im/nimserver/team/getMarkReadInfo.action";
    long tid;//	long	是	群id，群唯一标识，创建群时会返回
    long msgid;//	long	是	发送群已读业务消息时服务器返回的消息ID
    String fromAccid;//	String	是	消息发送者账号
    Boolean snapshot = false;//	Boolean	否	是否返回已读、未读成员的accid列表，默认为false

    public Map<String, String> buildParams() {
        Map<String, String> params = new HashMap<String, String>();
        params.put("tid", Long.toString(tid));
        params.put("msgid", Long.toString(msgid));
        params.put("fromAccid", fromAccid);
        params.put("snapshot", Boolean.toString(snapshot));
        return params;
    }
}
