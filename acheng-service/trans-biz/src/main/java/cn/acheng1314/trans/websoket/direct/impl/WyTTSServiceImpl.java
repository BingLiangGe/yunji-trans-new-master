package cn.acheng1314.trans.websoket.direct.impl;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.cache.ChannelsLanguageCache;
import cn.acheng1314.trans.dto.ws.v5.TTSControlDTO;
import cn.acheng1314.trans.entity.TransLangChannels;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.enums.ResponseStatusEnum;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.websoket.direct.cache.WangYouCache;
import cn.acheng1314.trans.websoket.direct.core.WyPool;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * @Title: TTS服务
 * @Author: X-TAN
 * @Date: 2020/5/14 11:33
 */
@Slf4j
@Service
public class WyTTSServiceImpl {

    @Autowired
    private WyPool wyPool;

    @Autowired
    private WangYouCache cacheComponent;

    @Autowired
    private ChannelsLanguageCache channelsLanguageCache;

    public void tts(Session session, String message, String token) {
        TTSControlDTO dto = JSONObject.parseObject(message, TTSControlDTO.class);
        if (StringUtils.isBlank(dto.getSeq())) {
            dto.fail(ResponseStatusEnum.SEQ_NOT_BLANK);
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (StringUtils.isBlank(dto.getAudioFormat())) {
            dto.fail(ResponseStatusEnum.AUDIO_FORMAT_FAIL);
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (null == dto.getTo() || 0 == dto.getTo()) {
            dto.fail(ResponseStatusEnum.TARGET_LANG_NOT_FOUND);
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (StringUtils.isBlank(dto.getData())) {
//            dto.setCode(HttpStatus.BAD_REQUEST.value());
//            dto.setMsg("data不能为空");
            session.sendText(JSON.toJSONString(dto));
            return;
        }

        TransLangChannels languageModel = channelsLanguageCache.getLanguageModel(dto.getTo(), TranslatorNameEnum.WANGYOU, TranslationModeEnum.TTS);
        if (null == languageModel) {
            dto.fail(ResponseStatusEnum.TARGET_LANG_NOT_FOUND);
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        cacheComponent.startInit(session, dto, dto.getSeq(), dto.getAudioFormat(), ActionEnum.getAction(dto.getAction()));
        wyPool.tts(dto.getSeq(), token, languageModel.getLanguageCode(), languageModel.getVoiceName(), dto.getData());
    }
}
