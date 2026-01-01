package cn.acheng1314.wangyou.enums;

/**
 * 安卓版本枚举
 */
public enum AndroidVersionEnum {

    ANDROID_10_1_0(29),
    ANDROID_9_1_0(28),
    ANDROID_8_1_0(27),
    ANDROID_8_0_0(26),
    ANDROID_7_1_1(25),
    ANDROID_7_0_0(24),
    ANDROID_6_0_0(23),
    ANDROID_5_1_0(22),
    ANDROID_5_0_0(21),
    ANDROID_4_4_W(20),
    ANDROID_4_4_0(19),
    ANDROID_4_3_0(18),
    ANDROID_4_2_0(17),
    ANDROID_4_1_0(16),
    ANDROID_4_0_3(15),
    ANDROID_4_0_0(14);

    private final Integer code;

    AndroidVersionEnum(int code) {
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }
}
