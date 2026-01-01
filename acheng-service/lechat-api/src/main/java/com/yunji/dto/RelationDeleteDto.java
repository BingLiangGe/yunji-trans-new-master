package com.yunji.dto;

import java.util.HashMap;
import java.util.Map;

import lombok.Data;

/*删除好友关系*/
@Data
public class RelationDeleteDto {
    String url = "https://api.netease.im/nimserver/friend/delete.action";
    String accid;    //String	是	发起者accid
    String faccid;    //String	是	要删除朋友的accid
    String isDeleteAlias;    //Boolean	否	是否需要删除备注信息默认false:不需要，true:需要

    public Map<String, String> buildParams() {
        Map<String, String> params = new HashMap<String, String>();
        params.put("accid", accid);
        params.put("faccid", faccid);
        if (null != isDeleteAlias && !"".equals(isDeleteAlias)) {
            params.put("isDeleteAlias", isDeleteAlias);
        }

        return params;
    }
}
