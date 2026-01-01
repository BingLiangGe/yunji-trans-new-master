package com.yunji.dto;

import java.util.HashMap;
import java.util.Map;

import lombok.Data;

/**
 * 任命管理员
 * 提升普通成员为群管理员，可以批量，但是一次添加最多不超过10个人
 */
@Data
public class AdvanceGroupAddMgrDto {

    String url = "https://api.netease.im/nimserver/team/addManager.action";

    String tid;//	String	是	网易云通信服务器产生，群唯一标识，创建群时会返回，最大长度128字符
    String owner;//	String	是	群主用户帐号，最大长度32字符
    String members;//	String	是	["aaa","bbb"](JSONArray对应的accid，如果解析出错会报414)，长度最大1024字符（一次添加最多10个管理员）

    public Map<String, String> buildParams() {
        Map<String, String> params = new HashMap<String, String>();
        params.put("tid", tid);
        params.put("owner", owner);
        params.put("members", members);

        return params;
    }

}
