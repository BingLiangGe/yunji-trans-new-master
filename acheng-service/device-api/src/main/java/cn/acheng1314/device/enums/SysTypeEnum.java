package cn.acheng1314.device.enums;

import lombok.Getter;

@Getter
public enum SysTypeEnum {

    SYS_DEFAULT_TYPE(0),
    USER_TYPE(1);

    private Integer code;

    SysTypeEnum(Integer code) {
        this.code = code;
    }
}
