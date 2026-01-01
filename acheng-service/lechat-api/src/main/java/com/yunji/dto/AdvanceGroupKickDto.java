package com.yunji.dto;

import java.util.HashMap;
import java.util.Map;

import javax.validation.constraints.NotBlank;

import lombok.Data;

/**
 * 踢人出群
 * 高级群踢人出群，需要提供群主accid以及要踢除人的accid。
 */
@Data
public class AdvanceGroupKickDto {

    String url = "https://api.netease.im/nimserver/team/kick.action";
    @NotBlank(message = "群id不能为空")
    String tid;//	String	是	网易云通信服务器产生，群唯一标识，创建群时会返回，最大长度128字符
    @NotBlank(message = "群主账号不能为空")
    String owner;//	String	是	群主的accid，用户帐号，最大长度32字符
    String member;//	String	否	被移除人的accid，用户账号，最大长度32字符;注：member或members任意提供一个，优先使用member参数
    @NotBlank(message = "踢出的成员不能为空")
    String members;//	String	否	["aaa","bbb"]（JSONArray对应的accid，如果解析出错，会报414）一次最多操作200个accid; 注：member或members任意提供一个，优先使用member参数
    String attach;//	String	否	自定义扩展字段，最大长度512

    public Map<String, String> buildParams() {
        Map<String, String> params = new HashMap<String, String>();
        params.put("tid", tid);
        params.put("owner", owner);
        if (null != member && !"".equals(member)) {
            params.put("member", member);
        }
        if (null != members && !"".equals(members)) {
            params.put("members", members);
        }
        return params;
    }

}
