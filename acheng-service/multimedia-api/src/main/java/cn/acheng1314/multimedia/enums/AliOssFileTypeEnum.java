package cn.acheng1314.multimedia.enums;

import lombok.Getter;
@Getter
public enum AliOssFileTypeEnum {

    IMAGE(1, "image/"),
    VIDEO(2, "video/"),
    VOICE(3, "voice/"),
    APK(4, "apk/");


    private final Integer type;
    private final String path;

    AliOssFileTypeEnum(Integer type, String path) {
        this.type = type;
        this.path = path;
    }

    public static AliOssFileTypeEnum getByType(Integer type) {
        AliOssFileTypeEnum[] values = AliOssFileTypeEnum.values();
        for (AliOssFileTypeEnum value : values) {
            if (value.type.equals(type)) {
                return value;
            }
        }
        return null;
    }
}
