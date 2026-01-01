package com.yunji.dto;

import java.util.HashMap;
import java.util.Map;

import lombok.Data;
/**
 * 获取好友关系
 */

/**查询某时间点起到现在有更新的双向好友*/
@Data
public class ImUserGetRelationDto {
    String url = "https://api.netease.im/nimserver/friend/get.action";
    String accid;//String	是	发起者accid
    Long updatetime;//Long	是	更新时间戳，接口返回该时间戳之后有更新的好友列表
    Long createtime;//Long	否	【Deprecated】定义同updatetime

    public Map<String, String> buildParams() {
        Map<String, String> params = new HashMap<String, String>();
        params.put("accid", accid);
        if (null != updatetime) {
            params.put("updatetime", Long.toString(updatetime));
        }

        if (null != createtime && 0 != createtime) {
            params.put("createtime", Long.toString(createtime));
        }
        return params;
    }
}
