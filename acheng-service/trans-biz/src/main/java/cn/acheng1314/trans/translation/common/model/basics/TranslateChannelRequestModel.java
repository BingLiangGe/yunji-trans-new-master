package cn.acheng1314.trans.translation.common.model.basics;

import acheng1314.cn.enums.AudioFormatEnum;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.translation.common.enums.TTSGenderEnum;
import cn.acheng1314.trans.translation.common.model.ChannelRequestModel;
import cn.acheng1314.wangyou.enums.SendAsrTypeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.Setter;

/**
 * @Title: 渠道基础服务参数请求封装
 * @Author: X-TAN
 * @Date: 2020/4/2 19:07
 */
@Getter
@Setter
public class TranslateChannelRequestModel extends ChannelRequestModel {
    /**
     * 声音TTS需要
     */
    private TTSGenderEnum ttsGender;

    /**
     * 音频名称
     */
    private String voiceName;

    /**
     * 源语言Code
     */
    private String sourcesLanguageCode;

    /**
     * 目标语言Code
     */
    private String targetLanguageCode;
    /**
     * 需要转换的数据-文本/音频
     * 文本必须是String 音频必须是byte[]
     */
    private Object data;

    /**
     * 提供日志打印data
     *
     * @return
     */
    public JSONObject logData() {
        JSONObject logJSON = JSON.parseObject(JSON.toJSONString(this));
        if (getTranslationMode().equals(TranslationModeEnum.ASR)) {
            if (data != null) {
                logJSON.put("data", ((byte[]) data).length);
            }
        }
        return logJSON;
    }
}
