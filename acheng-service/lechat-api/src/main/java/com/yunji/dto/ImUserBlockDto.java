package com.yunji.dto;

import lombok.Data;

/**
 * 1.封禁网易云通信ID后，此ID将不能再次登录。若封禁时，该id处于登录状态，则当前登录不受影响，仍然可以收发消息。封禁效果会在下次登录时生效。因此建议，将needkick设置为true，让该账号同时被踢出登录。
 * 2.封禁时踢出，会触发登出事件消息抄送。
 * 3.出于安全目的，账号创建后只能封禁，不能删除；封禁后账号仍计入应用内账号总数。
 */
@Data
public class ImUserBlockDto {
    String url = " https://api.netease.im/nimserver/user/block.action";
    String accid;    //String	是	网易云通信ID，最大长度32字符，必须保证一个	APP内唯一
    String needkick;//	String	否	是否踢掉被禁用户，true或false，默认false

}
