package com.yunji.dto;

import java.util.HashMap;
import java.util.Map;

import lombok.Data;

/*两人保持好友关系*/
@Data
public class RelationAddDto {
    String url = "https://api.netease.im/nimserver/friend/add.action";
    String accid;    //String	是	加好友发起者accid
    String faccid;    //String	是	加好友接收者accid
    String type;    //int	是	1直接加好友，2请求加好友，3同意加好友，4拒绝加好友
    String msg;    //String	否	加好友对应的请求消息，第三方组装，最长256字符
    String serverex;    //String	否	服务器端扩展字段，限制长度256 此字段client端只读，server端读写

    public Map<String, String> buildParams() {
        Map<String, String> params = new HashMap<String, String>();
        params.put("accid", accid);
        params.put("faccid", faccid);
        params.put("type", type);
        if (null != msg && !"".equals(msg)) {
            params.put("msg", msg);
        }
        if (null != serverex && !"".equals(serverex)) {
            params.put("serverex", serverex);
        }

        return params;
    }
}
