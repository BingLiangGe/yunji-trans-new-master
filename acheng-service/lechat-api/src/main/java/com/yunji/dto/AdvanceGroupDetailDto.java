package com.yunji.dto;

import java.util.HashMap;
import java.util.Map;

import lombok.Data;

/**
 * 查询指定群的详细信息（群信息+成员详细信息）
 */
@Data
public class AdvanceGroupDetailDto {

    String url = "https://api.netease.im/nimserver/team/queryDetail.action";

    Long tid;//	long	是	群id，群唯一标识，创建群时会返回

    public Map<String, String> buildParams() {
        Map<String, String> params = new HashMap<String, String>();
        params.put("tid", Long.toString(tid));

        return params;
    }


}
