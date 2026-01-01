package cn.acheng1314.user.enums;

import lombok.Getter;

import java.math.BigDecimal;

public enum UserDiskDefaultEnum {

    /**
     * 默认5G内存容量，单位kb
     */
    BALANCE(new BigDecimal(1024 * 1024 * 5));

    @Getter
    private final BigDecimal size;

    UserDiskDefaultEnum(BigDecimal size) {
        this.size = size;
    }

}
