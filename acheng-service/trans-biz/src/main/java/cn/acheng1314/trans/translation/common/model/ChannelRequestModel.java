package cn.acheng1314.trans.translation.common.model;

import acheng1314.cn.enums.AudioFormatEnum;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import lombok.Data;

/**
 * @Title: 渠道基础服务参数请求封装
 * @Author: X-TAN
 * @Date: 2020/4/2 19:07
 */
@Data
public class ChannelRequestModel {
    /**
     * 请求Id
     */
    private String requestId;

    /**
     * 渠道
     */
    private TranslatorNameEnum translatorName;

    /**
     * 翻译服务类型
     */
    private TranslationModeEnum translationMode;


    /**
     * 是否压缩asr
     */
    private AudioFormatEnum audioFormat;
}
