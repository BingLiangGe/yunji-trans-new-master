package com.yunji.dto;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import lombok.Data;

@Data
public class ImUserTokenUpdateDto {

    String url = "https://api.netease.im/nimserver/user/update.action";
    String accid;//	String	是	网易云通信ID，最大长度32字符，必须保证一个APP内唯一
    String props;//	String	否	json属性，第三方可选填，最大长度1024字符
    String token;//	String	否	网易云通信ID可以指定登录token值，最大长度128字符


    public Map<String, String> buildParams() {
        Map<String, String> params = new HashMap<String, String>();
        params.put("accid", accid);
        if (null != props && !"".equals(props)) {
            params.put("props", props);
        }
        if (null != token && !"".equals(token)) {
            params.put("token", token);
        }
        return params;
    }
}
