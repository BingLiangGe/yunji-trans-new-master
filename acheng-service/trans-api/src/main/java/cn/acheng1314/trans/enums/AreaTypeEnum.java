package cn.acheng1314.trans.enums;

import lombok.Getter;

public enum AreaTypeEnum {
    COUNTRY("country"),
    PROVINCE("province"),
    CITY("city"),
    DEF("default");

    @Getter
    private final String type;

    AreaTypeEnum(String type) {
        this.type = type;
    }

    public static AreaTypeEnum getType(String type) {
        for (AreaTypeEnum value : AreaTypeEnum.values()) {
            if (value.type.equalsIgnoreCase(type)) {
                return value;
            }
        }
        return AreaTypeEnum.DEF;
    }
}
