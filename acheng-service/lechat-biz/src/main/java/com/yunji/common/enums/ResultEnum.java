package com.yunji.common.enums;

import lombok.Data;
import lombok.Getter;

@Getter
public enum ResultEnum {
    SUCCESS(1, "成功"),
    ERROR(0, "失败"),
    ;

    private Integer code;
    private String message;

    ResultEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }


}
