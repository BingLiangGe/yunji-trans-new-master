package com.yunji.dto;

import java.util.HashMap;
import java.util.Map;

import lombok.Data;

/**
 * 获取某用户所加入的群信息
 */
@Data
public class AdvanceGroupGetJoinGroupDto {

    String url = " https://api.netease.im/nimserver/team/joinTeams.action";

    String accid;//	String	是	要查询用户的accid


    public Map<String, String> buildParams() {
        Map<String, String> params = new HashMap<String, String>();
        params.put("accid", accid);


        return params;
    }

}
