package com.yunji.dto;

import java.util.HashMap;
import java.util.Map;

import javax.validation.constraints.NotBlank;

import lombok.Data;

/**
 * 解散群
 * 删除整个群，会解散该群，需要提供群主accid，谨慎操作！
 */
@Data
public class AdvanceGroupRemoveDto {

    String url = "https://api.netease.im/nimserver/team/remove.action";
    @NotBlank(message = "groupId不能为空")
    String groupUid;
    @NotBlank(message = "群id不能为空")
    String tid;//	String	是	网易云通信服务器产生，群唯一标识，创建群时会返回，最大长度128字符
    @NotBlank(message = "群主账号不能为空")
    String owner;//	String	是	群主用户帐号，最大长度32字符

    public Map<String, String> buildParams() {
        Map<String, String> params = new HashMap<String, String>();
        params.put("tid", tid);
        params.put("owner", owner);

        return params;
    }

}
