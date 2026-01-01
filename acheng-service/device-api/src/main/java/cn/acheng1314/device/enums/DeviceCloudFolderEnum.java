package cn.acheng1314.device.enums;

import lombok.Getter;

public enum DeviceCloudFolderEnum {

    FILE(1),
    FOLDER(0);

    @Getter
    private final Integer code;

    DeviceCloudFolderEnum(Integer code) {
        this.code = code;
    }
}
