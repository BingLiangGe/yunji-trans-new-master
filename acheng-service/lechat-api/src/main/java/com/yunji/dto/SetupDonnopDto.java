package com.yunji.dto;

import lombok.Data;

@Data
public class SetupDonnopDto {
    String url = "https://api.netease.im/nimserver/user/setDonnop.action";

    String accid;//	String	是	用户帐号
    String donnopOpen;//	String	是	桌面端在线时，移动端是否不推送：	true:移动端不需要推送，false:移动端需要推送

}
