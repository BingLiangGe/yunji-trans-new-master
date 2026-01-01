package cn.acheng1314.app.enums;

import lombok.Getter;

public enum AppDefaultNameEnum {

    TWS("tws_"),

    DEFAULT("yunji_");

    @Getter
    private final String name;

    AppDefaultNameEnum(String name) {
        this.name = name;
    }

    public static AppDefaultNameEnum getName(String name){
        for (AppDefaultNameEnum value : AppDefaultNameEnum.values()) {
            if (value.name().equalsIgnoreCase(name)){
                return value;
            }
        }
        return null;
    }
}
