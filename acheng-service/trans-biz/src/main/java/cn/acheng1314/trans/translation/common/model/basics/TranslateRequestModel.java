package cn.acheng1314.trans.translation.common.model.basics;

import acheng1314.cn.enums.AudioFormatEnum;
import cn.acheng1314.trans.translation.TranslatorElection;
import cn.acheng1314.trans.translation.common.enums.TTSGenderEnum;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.wangyou.enums.SendAsrTypeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

/**
 * @Title: 翻译请求参数
 * @Author: X-TAN
 * @Date: 2020/4/2 19:07
 */
@Getter
@Builder(toBuilder = true)
public class TranslateRequestModel {

    /**
     * ip地址
     */
    private final String ip;

    /**
     * 时间戳
     */
    private final String seq;

    /**
     * 请求Id
     */
    private final String requestId;

    /**
     * 翻译方式
     */
    private final TranslationModeEnum translationMode;

    /**
     * 设备编号
     */
    private final String deviceTag;

    /**
     * 音频是否是压缩的
     */
    private final AudioFormatEnum audioFormat;

    /**
     * 源语言Id
     */
    private final Integer sourcesLanguageId;

    /**
     * 目标语言Id
     */
    private final Integer targetLanguageId;

    /**
     * 需要转换的数据
     * 仅仅限于byte[] 与 String 格式的的请求内容
     * 与翻译方式挂钩
     * TT模式传入内容为，String格式的文本内容
     * TTS模式传入内容为，String格式的文本内容
     * ASR模式传入内容为，byte[]格式的音频文件流内容
     */
    private final Object data;

    /**
     * 翻译者
     * 非必填
     * 在可以等待数据接收的过程中，可以通过{@link TranslatorElection}来获取翻译者，举例ASR
     * 如果未填写，调用翻译服务也会通过{@link TranslatorElection}来获取一个翻译者
     * 如果没有要求在前置条件进行翻译者选定，建议不要填写该值
     */
    private final TranslatorNameEnum translator;

    /**
     * 语音字节数据
     */
    private final List<String> hexData;

    /**
     * TTS请求时决定音频发声性别的字段
     */
    private final TTSGenderEnum ttsGender;

    /**
     * 提供日志打印data
     *
     * @return
     */
    public JSONObject logData() {
        JSONObject logJSON = JSON.parseObject(JSON.toJSONString(this));
        if (translationMode.equals(TranslationModeEnum.ASR)) {
            if (null != data) {
                logJSON.put("data", ((byte[]) data).length);
            }
        }
        return logJSON;
    }
}
