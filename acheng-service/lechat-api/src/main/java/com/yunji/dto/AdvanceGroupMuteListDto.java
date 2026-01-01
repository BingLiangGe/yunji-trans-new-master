package com.yunji.dto;

import java.util.HashMap;
import java.util.Map;

import lombok.Data;

/**
 * 高级群
 * 禁言群成员
 */
@Data
public class AdvanceGroupMuteListDto {

    String url = "https://api.netease.im/nimserver/team/muteTlist.action";
    String tid;//	String	是	网易云通信服务器产生，群唯一标识，创建群时会返回
    String owner;//	String	是	群主accid
    String accid;//	String	是	禁言对象的accid
    int mute;//	int	是	1-禁言，0-解禁

    public Map<String, String> buildParams() {
        Map<String, String> params = new HashMap<String, String>();
        params.put("tid", tid);
        params.put("owner", owner);
        params.put("accid", accid);
        params.put("mute", Integer.toString(mute));
        return params;
    }
}
