package cn.acheng1314.trans.enums;

import lombok.Getter;

public enum DefaultChannelEnum {

    YUNJI(10L);

    @Getter
    private Long id;

    DefaultChannelEnum(Long id) {
        this.id = id;
    }
}
