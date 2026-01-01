package com.yunji.dto;

import lombok.Data;

/**
 * 账号全局禁言音视频
 * 设置或取消账号是否可以发起音视频功能；
 * 账号被设置为禁用音视频后，不能发起点对点音视频、创建多人音视频、发起点对点白板、创建多人白板
 */
@Data
public class SetupMuteAvDto {
    String url = "https://api.netease.im/nimserver/user/muteAv.action";
    String accid;//	String	是	用户帐号
    String mute;//	Boolean	是	是否全局禁言：	true：全局禁言，false:取消全局禁言

}
