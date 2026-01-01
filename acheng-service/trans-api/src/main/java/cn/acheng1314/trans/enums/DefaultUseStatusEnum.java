package cn.acheng1314.trans.enums;

import lombok.Getter;

public enum DefaultUseStatusEnum {

    TRUE(1),

    FALSE(0);

    @Getter
    private final Integer status;

    DefaultUseStatusEnum(Integer status) {
        this.status = status;
    }
}
