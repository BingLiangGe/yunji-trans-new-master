package cn.acheng1314.trans.enums;

import acheng1314.cn.exceptions.ValidFailedException;

public enum AsrActionEnum {

    start,

    doing,

    end;


    public static AsrActionEnum nameOf(String name) {
        for (AsrActionEnum value : AsrActionEnum.values()) {
            if (value.name().equalsIgnoreCase(name)) {
                return value;
            }
        }
        throw new ValidFailedException("指令错误");
    }

}
