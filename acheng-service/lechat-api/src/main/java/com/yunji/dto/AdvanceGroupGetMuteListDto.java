package com.yunji.dto;

import java.util.HashMap;
import java.util.Map;

import lombok.Data;

/**
 * 获取群组禁言的成员列表
 **/
@Data
public class AdvanceGroupGetMuteListDto {

    String url = "https://api.netease.im/nimserver/team/listTeamMute.action";

    String tid;//	String	是	网易云通信服务器产生，群唯一标识，创建群时会返回
    String owner;//	String	是	群主的accid

    public Map<String, String> buildParams() {
        Map<String, String> params = new HashMap<String, String>();
        params.put("tid", tid);
        params.put("owner", owner);

        return params;
    }
}
