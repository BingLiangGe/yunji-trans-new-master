package cn.acheng1314.device.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.stream.Stream;

/**
 * 支付状态
 */
@Getter
@AllArgsConstructor
public enum PayStatusEnum {
    NOT_PAY(0, "待支付"),
    PAY_ING(1, "支付中"),
    PAY_SUCCESS(2, "支付成功"),
    PAY_FAIL(3, "支付失败"),
    CANCEL(4, "取消支付");
    /**
     * code码
     */
    private final Integer code;
    /**
     * 描述
     */
    private final String desc;

    public static PayStatusEnum getEnum(Integer code) {
        return Stream.of(PayStatusEnum.values()).filter(item -> item.getCode().equals(code)).findFirst().orElse(null);
    }
}
