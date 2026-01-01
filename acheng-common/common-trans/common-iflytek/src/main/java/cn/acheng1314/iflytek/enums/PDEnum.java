package cn.acheng1314.iflytek.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 垂直领域个性化参数枚举
 */
@Getter
@AllArgsConstructor
public enum PDEnum {

    COURT("法院"),

    EDU("教育"),

    FINANCE("金融"),

    MEDICAL("医疗"),

    TECH("科技");

    private final String name;
}

