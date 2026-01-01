package cn.acheng1314.trans.enums;


import acheng1314.cn.exceptions.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.stream.Stream;

/**
 * @Title: 翻译者服务名
 * @Author: X-TAN
 * @Date: 2020/4/2 17:40
 */
@Getter
@AllArgsConstructor
public enum TranslatorNameEnum {
    /**
     * 百度
     */
    BAIDU,

    /**
     * 谷歌
     */
    GOOGLE,

    /**
     * 微软
     */
    MICROSOFT,

    /**
     * 有道
     */
    YOUDAO,

    /**
     * aleFen
     */
    ALEFEN,

    /**
     * 小牛
     */
    NIU,
    /**
     * 科大讯飞
     */
    IFLYTEK,
    /**
     * 阿里云
     */
    ALIYUN,

    /**
     * 网优
     */
    WANGYOU,

    /**
     * 云集开放平台
     */
    YUNJI;

    /**
     * 获取翻译者
     *
     * @param name
     * @return
     */
    public static TranslatorNameEnum getTranslatorName(String name) {
        return Stream.of(TranslatorNameEnum.values()).filter(item -> item.name().equals(name)).findFirst().orElseThrow(() -> new BusinessException("无法匹配翻译者，传入翻译者翻译者名称错误：" + name));
    }
}
