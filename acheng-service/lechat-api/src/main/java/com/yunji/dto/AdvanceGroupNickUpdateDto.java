package com.yunji.dto;

import java.util.HashMap;
import java.util.Map;

import javax.validation.constraints.NotBlank;

import lombok.Data;

/**
 * 修改群昵称
 * 修改指定账号在群内的昵称
 */
@Data
public class AdvanceGroupNickUpdateDto {

    String url = "https://api.netease.im/nimserver/team/updateTeamNick.action";
    @NotBlank(message = "群id不能为空")
    String tid;//	String	是	群唯一标识，创建群时网易云通信服务器产生并返回
    @NotBlank(message = "群主不能为空")
    String owner;//	String	是	群主 accid
    @NotBlank(message = "群成员不能为空")
    String accid;//	String	是	要修改群昵称的群成员 accid
    @NotBlank(message = "昵称不能为空")
    String nick;//	String	否	accid 对应的群昵称，最大长度32字符
    String custom;//	String	否	自定义扩展字段，最大长度1024字节

    public Map<String, String> buildParams() {
        Map<String, String> params = new HashMap<String, String>();
        params.put("tid", tid);
        params.put("owner", owner);
        params.put("accid", accid);
        if (null != nick && !"".equals(nick)) {
            params.put("nick", nick);
        }
        if (null != custom && !"".equals(custom)) {
            params.put("custom", custom);
        }


        return params;
    }

}
