package cn.acheng1314.trans.enums;

import lombok.Getter;

public enum DocumentTransStatusEnum {

    DOING("翻译中"),

    SUCCESS("翻译成功"),

    FAIL("翻译失败");

    @Getter
    private String message;

    DocumentTransStatusEnum(String message) {
        this.message = message;
    }
}
