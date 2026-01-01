package com.yunji.dto;

import java.util.HashMap;
import java.util.Map;

import javax.validation.constraints.NotBlank;

import lombok.Data;

/**
 * 移交群主
 * 换群主身份；
 * 群主可以选择离开此群，还是留下来成为普通成员。
 */
@Data
public class AdvanceGroupHandOverDto {

    String url = "https://api.netease.im/nimserver/team/changeOwner.action";
    @NotBlank(message = "群id不能为空")
    String tid;//	String	是	网易云通信服务器产生，群唯一标识，创建群时会返回，最大长度128字符
    @NotBlank(message = "群主账号不能为空")
    String owner;//	String	是	群主用户帐号，最大长度32字符
    @NotBlank(message = "新群主账号不能为空")
    String newowner;//	String	是	新群主帐号，最大长度32字符
    @NotBlank(message = "群主解除群主时是否离开群不能为空")
    String leave;//	int	是	1:群主解除群主后离开群，2：群主解除群主后成为普通成员。其它414

    public Map<String, String> buildParams() {
        Map<String, String> params = new HashMap<String, String>();
        params.put("tid", tid);
        params.put("owner", owner);
        params.put("newowner", newowner);
        params.put("leave", leave);

        return params;
    }
}
