package cn.acheng1314.im.enums;

import lombok.Getter;

@Getter
public enum UserOnlineEnum {

    /**
     * 在线
     */
    ONLINE(1),
    /**
     * 离线
     */
    OFFLINE(0);

    private final Integer status;

    UserOnlineEnum(Integer status ) {
        this.status = status;
    }

}
