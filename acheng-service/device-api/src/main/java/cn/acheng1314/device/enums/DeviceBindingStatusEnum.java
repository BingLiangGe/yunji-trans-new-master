package cn.acheng1314.device.enums;

import lombok.Getter;

public enum DeviceBindingStatusEnum {
    //解绑
    UN_BINDING(-2),

    //绑定失败
    FAILED_BINDING(-1),

    //绑定中
    BINDING_ING(1),

    //成功
    SUCCESS(2);

    @Getter
    private Integer status;

    DeviceBindingStatusEnum(Integer status) {
        this.status = status;
    }
}
