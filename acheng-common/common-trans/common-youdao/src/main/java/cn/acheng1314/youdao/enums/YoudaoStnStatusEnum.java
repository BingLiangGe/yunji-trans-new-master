package cn.acheng1314.youdao.enums;

import lombok.Getter;

/**
 * 有道stn翻译的状态枚举
 */
public enum YoudaoStnStatusEnum {

    /**
     * 超时未操作  自动断开链接
     */
    timeout("304"),
    /**
     * 处理成功
     */
    ok("0");

    @Getter
    private final String code;

    YoudaoStnStatusEnum(String code) {
        this.code = code;
    }
}
