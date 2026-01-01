package cn.acheng1314.admin.enums;

import lombok.Getter;

public enum DeviceSignCodeEnum {

    DEFAULT("FC08204D123SWSD12");

    @Getter
    private String signCode;

    DeviceSignCodeEnum(String signCode) {
        this.signCode = signCode;
    }
}
