package com.yunji.dto;

import lombok.Data;

/**
 * 查看指定用户的黑名单和静音列表
 * POST https://api.netease.im/nimserver/user/listBlackAndMuteList.action HTTP/1.1
 * Content-Type:application/x-www-form-urlencoded;charset=utf-8
 */
@Data
public class RelationSelectBlackListDto {
    String url = "https://api.netease.im/nimserver/user/listBlackAndMuteList.action";

    String accid;//	String	是	用户帐号，最大长度32字符，必须保证一个APP内唯一
}
