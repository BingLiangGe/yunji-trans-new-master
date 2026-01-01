package cn.acheng1314.iflytek.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 需要进行敏感词检测(has_sensitive为true)时必传
 */
@Getter
@AllArgsConstructor
public enum SensitiveTypeEnum {

    /**
     * 0(默认词库)
     */
    DEFAULT(0),

    /**
     * 1(自定义敏感词)
     */
    CUSTOM(1);

    private final Integer value;
}