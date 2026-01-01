package cn.acheng1314.device.enums;

import lombok.Getter;

public enum ComponentType {

    //设备功能
    DEVICE_FUNCTION(0),
    //设备服务
    DEVICE_SERVER(1);

    @Getter
    private Integer key;

    ComponentType(Integer key) {
        this.key = key;
    }
}
