package cn.acheng1314.device.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 余额操作类型
 */
@Getter
@AllArgsConstructor
public enum BalanceOperationEnum {
    ADD("+", "增加"),
    REDUCE("-", "减少");
    /**
     * code码
     */
    private String code;
    /**
     * 描述
     */
    private String desc;


}
