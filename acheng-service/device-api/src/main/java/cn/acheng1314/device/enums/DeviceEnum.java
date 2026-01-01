package cn.acheng1314.device.enums;


import lombok.Getter;

/**
 * @ClassName AuthCodeEnum
 * @Description 短信验证码信息
 * @Author qinghua
 * @Date 2018/11/12 0:45
 * @Version 1.0
 **/
@Getter
public enum DeviceEnum {


    DEVICE_CODE_ERROR(2001, "配对code不正确"),
    PAIR_CODE_NOT_EXISTS(2002, "配对码已失效"),

    DEVICE_ID_EMPTY(2003, "设备ID不能为空"),
    PAIR_CODE_EMPTY(2004, "配对码不能为空"),
    PAIR_IS_BINDING(2005, "设备已绑定,还没有解除绑定"),
    ACTIVE_FAIL(2006, "设备激活失败"),
    DEVICE_NOT_FIND(2007, "未找到对应设备");
    private Integer code;

    private String message;

    DeviceEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
