package cn.acheng1314.device.enums;


import lombok.Getter;

/**
 * app升级包类型类型
 *
 * @author cheng
 */
public enum AppTypeEnum {

    /**
     * 升级包类型：完整包
     */
    fullPackage(1, "整包升级"),
    /**
     * 升级包类型：拆分包
     */
    miniPackage(2, "拆分包升级");

    @Getter
    private final Integer code;
    @Getter
    private final String msg;

    AppTypeEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    /**
     * 根据code获取appType
     *
     * @param code
     * @return
     */
    public static AppTypeEnum getAppTypeByCode(Integer code) {
        for (AppTypeEnum value : AppTypeEnum.values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }

}
