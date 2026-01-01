package cn.acheng1314.operator.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 折扣类型
 */
@Getter
@AllArgsConstructor
public enum DiscountTypeEnum {
    NONE("NONE", "无"),
    DISCOUNT("DISCOUNT", "折扣"),
    REDUCE("REDUCE", "减免");
    /**
     * code码
     */
    private String code;
    /**
     * 描述
     */
    private String desc;

    public static DiscountTypeEnum checkCode(String code) {
        DiscountTypeEnum discountTypeEnum = Arrays.stream(DiscountTypeEnum.values())
                .filter(typeEnum -> typeEnum.getCode().equals(code))
                .findFirst().orElse(null);
        return discountTypeEnum;
    }

}
