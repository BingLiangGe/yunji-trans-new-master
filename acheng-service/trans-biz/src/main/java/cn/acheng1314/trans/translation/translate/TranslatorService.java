package cn.acheng1314.trans.translation.translate;

import cn.acheng1314.trans.translation.common.model.ChannelRequestParamsModel;
import cn.acheng1314.trans.translation.common.model.ChannelResponseModel;
import cn.acheng1314.trans.translation.common.model.basics.TranslateChannelRequestModel;

/**
 * @Title: 翻译者接口
 * @Author: X-TAN
 * @Date: 2020/4/2 17:43
 */
public interface TranslatorService {

    /**
     * 文字转文字
     *
     * @param request
     * @return
     */
    ChannelResponseModel textToText(TranslateChannelRequestModel request, ChannelRequestParamsModel params);

    /**
     * 语音转文字
     *
     * @param request
     * @return
     */
    ChannelResponseModel voiceToText(TranslateChannelRequestModel request, ChannelRequestParamsModel params);

    /**
     * 文字转语音
     *
     * @param request
     * @return
     */
    ChannelResponseModel textToVoice(TranslateChannelRequestModel request, ChannelRequestParamsModel params);
}
