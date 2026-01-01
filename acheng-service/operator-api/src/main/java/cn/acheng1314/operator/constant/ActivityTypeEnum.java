package cn.acheng1314.operator.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 活动类型枚举
 */
@Getter
@AllArgsConstructor
public enum ActivityTypeEnum {

    RESOURCES("RESOURCES", "设备资源"),
    COUPON("COUPON", "优惠劵");
    /**
     * code码
     */
    private String code;
    /**
     * 描述
     */
    private String desc;

    public static ActivityTypeEnum checkCode(String code) {
        ActivityTypeEnum activityTypeEnum = Arrays.stream(ActivityTypeEnum.values())
                .filter(typeEnum -> typeEnum.getCode().equals(code))
                .findFirst().orElse(null);
        return activityTypeEnum;
    }
}
