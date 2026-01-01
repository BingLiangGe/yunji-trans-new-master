package cn.acheng1314.trans.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.stream.Stream;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/20 15:10
 */
@Getter
@AllArgsConstructor
public enum TranslateStatusEnum {


    FAIL("翻译失败"),

    DOING("翻译中"),

    SUCCESS("翻译完成");

    private final String desc;

    public static TranslateStatusEnum getStatus(String status) {
        return Stream.of(TranslateStatusEnum.values()).filter(item -> item.name().equals(status)).findFirst().orElse(null);
    }
}
