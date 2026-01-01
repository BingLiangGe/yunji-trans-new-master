package com.yunji.dto;

import java.util.HashMap;
import java.util.Map;

import lombok.Data;

/**
 * 将群组整体禁言
 * 禁言群组，普通成员不能发送消息，创建者和管理员可以发送消息
 */
@Data
public class AdvanceGroupMuteAllDto {

    String url = "https://api.netease.im/nimserver/team/muteTlistAll.action";

    String tid;//	String	是	网易云通信服务器产生，群唯一标识，创建群时会返回
    String owner;//	String	是	群主的accid
    String mute;//	String	否	true:禁言，false:解禁(mute和muteType至少提供一个，都提供时按mute处理)
    int muteType;//	int	否	禁言类型 0:解除禁言，1:禁言普通成员 3:禁言整个群(包括群主)


    public Map<String, String> buildParams() {
        Map<String, String> params = new HashMap<String, String>();
        params.put("tid", tid);
        params.put("owner", owner);
        if (null != mute && !"".equals(mute)) {
            params.put("mute", mute);
        }
        params.put("muteType", Integer.toString(muteType));
        return params;
    }
}
