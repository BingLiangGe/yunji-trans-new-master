package acheng1314.cn.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum SignErrorCodeEnum {

    OK(4000, "成功"),
    DEVICE_NOT_FOUND(4001, "未到找设备资源!"),
    DEVICE_ACTIVE_STATUS(4002, "设备未激活!"),
    SDK_VERSION_NOT_FOUND(4003, "未找到对应的sdkVersion的资源!"),
    SIGN_CANT_RESOLVED(4004, "无法解析的sign!"),
    IMEI_NOT_BLANK(4005, "IMEI不能为空!"),
    DYNAMIC_CODE_CHECK_FAIL(4006, "动态码校验失败!"),
    SPECIAL_VALUE_CHECK_FAIL(4007, "特殊值不正确!"),
    APPIP_CHECK_FAIL(4008, "商户号错误!"),
    API_VERSION_CHECK_FAIL(4009, "API版本错误!"),
    DATE_EXPIRE(4010, "无效的时间!"),
    PARSE_DATE_ERROR(4011, "无法解析的时间!"),
    USER_NOT_FOUND(4012, "未找到绑定渠道的用户资源!"),
    TYPE_ERROR(4013, "错误的sdkType!"),
    INTERNAL_SERVER_ERROR(5000, "服务繁忙!");

    private final Integer code;

    private final String msg;
}
