package com.yunji.dto;

import java.util.HashMap;
import java.util.Map;

import lombok.Data;

/**
 * 群信息与成员列表查询
 * 高级群信息与成员列表查询，一次最多查询30个群相关的信息，跟据ope参数来控制是否带上群成员列表；
 * 查询群成员会稍微慢一些，所以如果不需要群成员列表可以只查群信息；
 * 此接口受频率控制，某个应用一分钟最多查询30次，超过会返回416，并且被屏蔽一段时间；
 * 群成员的群列表信息中增加管理员成员admins的返回。
 **/
@Data
public class AdvanceGroupQueryDto {
    String url = "https://api.netease.im/nimserver/team/query.action";
    String tids;//	String	是	群id列表，如["3083","3084"]
    int ope;//	int	是	1表示带上群成员列表，0表示不带群成员列表，只返回群信息

    public Map<String, String> buildParams() {
        Map<String, String> params = new HashMap<String, String>();
        params.put("tids", tids);

        params.put("ope", Integer.toString(ope));

        return params;
    }

}
