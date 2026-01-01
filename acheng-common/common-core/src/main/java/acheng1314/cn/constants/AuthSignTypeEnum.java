package acheng1314.cn.constants;

public enum AuthSignTypeEnum {

    MOBILE,

    DEVICE,

    H5,

    TWS;

    public static AuthSignTypeEnum getEnum(String type) {
        for (AuthSignTypeEnum value : AuthSignTypeEnum.values()) {
            if (value.name().equalsIgnoreCase(type)) return value;
        }
        return null;
    }
}
