package cn.acheng1314.operator.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 到期时间类型枚举
 */
@Getter
@AllArgsConstructor
public enum ExpireTypeEnum {

    LONG_TERM("LONG_TERM", "长期"),
    SPECIFY_TIME("SPECIFY_TIME", "指定时间"),
    EXPIRE_DATE("EXPIRE_DATE", "获取后有效天数");
    /**
     * code码
     */
    private String code;
    /**
     * 描述
     */
    private String desc;

    public static ExpireTypeEnum checkCode(String code) {
        ExpireTypeEnum expireTypeEnum = Arrays.stream(ExpireTypeEnum.values())
                .filter(typeEnum -> typeEnum.getCode().equals(code))
                .findFirst().orElse(null);
        return expireTypeEnum;
    }
}
