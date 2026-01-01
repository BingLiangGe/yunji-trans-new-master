package com.yunji.enums;

import lombok.Data;
import lombok.Getter;

@Getter
public enum ImResultEnum {
    REGISTER_SUCCESS(1001, "注册成功"),
    REGISTER_ERROR(1002, "注册失败"),
    REGISTER_REPEAT(1003, "重复注册"),
    ADD_FRIEND_ERROR(1004, "好友添加失败"),
    DEL_FRIEND_ERROR(1005, "好友删除失败"),
    ADD_GROUP_ERROR(1006, "创建群失败"),
    JOIN_GROUP_ERROR(1007, "拉人入群失败"),
    DEL_GROUP_NOT_PRIVILEGE(1008, "没有权限删除解散群"),
    DEL_GROUP_ERROR(1009, "删除群出错"),
    KICK_GROUP_ERROR(1010, "踢人出群失败"),
    UPDATE_GROUP_ERROR(1011, "群修改失败"),
    LEAVE_GROUP_ERROR(1012, "退群失败"),
    MODIFY_NICK_ERROR(1013, "修改昵称失败"),
    UPDATE_FRIEND_ERROR(1014, "修改好友失败"),
    EVENT_LIST_ADD_ERROR(1015, "消息列表添加失败"),
    GROUP_NOT_EXISTS(1016, "群组不存在"),
    ;

    private Integer code;
    private String message;

    ImResultEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

}
