package com.yunji.dto;

import java.util.HashMap;
import java.util.Map;

import lombok.Data;

/**
 * 设置黑名单/静音
 */
@Data
public class RelationSetBlackListDto {
    String url = "https://api.netease.im/nimserver/user/setSpecialRelation.action";
    String accid;//	String	是	用户帐号，最大长度32字符，必须保证一个APP内唯一
    String targetAcc;//	String	是	被加黑或加静音的帐号
    String relationType;//int	是	本次操作的关系类型,1:黑名单操作，2:静音列表操作value	int	是	操作值，0:取消黑名单或静音，1:加入黑名单或静音
    String value;//	int	是	操作值，0:取消黑名单或静音，1:加入黑名单或静音

    public Map<String, String> buildParams() {
        Map<String, String> params = new HashMap<String, String>();
        params.put("accid", accid);
        params.put("targetAcc", targetAcc);
        params.put("relationType", relationType);
        params.put("value", value);
        return params;
    }


}
