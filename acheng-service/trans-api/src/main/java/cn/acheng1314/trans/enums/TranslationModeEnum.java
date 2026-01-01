package cn.acheng1314.trans.enums;

import acheng1314.cn.exceptions.BusinessException;

import java.util.stream.Stream;

/**
 * @Title: 翻译方式
 * @Author: X-TAN
 * @Date: 2020/4/3 15:21
 */
public enum TranslationModeEnum {
    /**
     * 文字转文字
     */
    TT,

    /**
     * 音频转文字
     */
    ASR,

    /**
     * 文字转音频
     */
    TTS,
    /**
     * 异步转写
     */
    AASR,

    /**
     * 异步转写
     */
    RASR;

    public static TranslationModeEnum getTranslationMode(String name) {
        return Stream.of(TranslationModeEnum.values())
                .filter(item -> item.name().equalsIgnoreCase(name))
                .findFirst().orElseThrow(() -> new BusinessException("找不到对应的服务" + name + "不存在"));
    }
}
