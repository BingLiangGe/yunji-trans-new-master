package cn.acheng1314.im.enums;

import lombok.Getter;

@Getter
public enum FriendStatusEnum {
    /**
     * 删除
     */
    DELETE(-1),
    /**
     * 拉黑
     */
    BLOCK(0),
    /**
     * 正常
     */
    NORMAL(1);

    private final Integer status;

    FriendStatusEnum(Integer status ) {
        this.status = status;
    }
}
