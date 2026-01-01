package cn.acheng1314.trans.enums;

import lombok.Getter;

/**
 * 新老版本标示
 */
public enum  VersionTagEnum {

    version("v3"),

    version_v5("v5");

    @Getter
    private String tag;

    VersionTagEnum(String tag) {
        this.tag = tag;
    }
}
