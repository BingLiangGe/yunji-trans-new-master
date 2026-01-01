package com.yunji.dto;

import java.util.HashMap;
import java.util.Map;

import lombok.Data;

/**
 * 高级群
 * 修改消息提醒开关
 */
@Data
public class AdvanceGroupMsgRemindDto {
    String url = "https://api.netease.im/nimserver/team/muteTeam.action";
    String tid;    //String	是	网易云通信服务器产生，群唯一标识，创建群时会返回
    String accid;//	String	是	要操作的群成员accid
    String ope;//int	是	1：关闭消息提醒，2：打开消息提醒，其他值无效

    public Map<String, String> buildParams() {
        Map<String, String> params = new HashMap<String, String>();
        params.put("tid", tid);
        params.put("accid", accid);
        params.put("ope", ope);

        return params;
    }
}
