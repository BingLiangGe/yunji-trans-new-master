package com.yunji.dto;

import lombok.Data;

/**
 * 账号全局禁言
 * 设置或取消账号的全局禁言状态；
 * 账号被设置为全局禁言后，不能发送“点对点”、“群”、“聊天室”消息
 */
@Data
public class SetupBannedMessageDto {
    String url = "https://api.netease.im/nimserver/user/mute.action";
    String accid;    //String	是	用户帐号
    Boolean mute;    //Boolean	是	是否全局禁言：	true：全局禁言，false:取消全局禁言

}
