package com.yunji.dto;

import java.util.HashMap;
import java.util.Map;

import lombok.Data;

/*更新好友相关信息，如加备注名，必须是好友才可以*/
@Data
public class RelationUpdateFriendInfoDto {
    String url = "https://api.netease.im/nimserver/friend/update.action";
    String accid;    //String	是	发起者accid
    String faccid;    //String	是	要修改朋友的accid
    String alias;    //String	否	给好友增加备注名，限制长度128，可设置为空字符串
    String ex;    //String	否	修改ex字段，限制长度256，可设置为空字符串
    String serverex;    //String	否	修改serverex字段，限制长度256，可设置为空字符串此字段client端只读，server端读写

    public Map<String, String> buildParams() {
        Map<String, String> params = new HashMap<String, String>();
        params.put("accid", accid);
        params.put("faccid", faccid);

        if (null != alias && !"".equals(alias)) {
            params.put("alias", alias);
        }
        if (null != ex && !"".equals(ex)) {
            params.put("ex", ex);
        }
        if (null != serverex && !"".equals(serverex)) {
            params.put("serverex", serverex);
        }

        return params;
    }

}
