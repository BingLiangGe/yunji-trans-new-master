package cn.acheng1314.trans.websoket.direct.impl;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.cache.ChannelsLanguageCache;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.v5.TSControlDTO;
import cn.acheng1314.trans.dto.ws.v5.TTControlDTO;
import cn.acheng1314.trans.entity.TransLangChannels;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.enums.ResponseStatusEnum;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.websoket.v5.service.impl.TTMessageV5ServiceImpl;
import cn.acheng1314.trans.websoket.direct.cache.WangYouCache;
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
public class WyTSServiceImpl {

    @Autowired
    private WangYouCache cacheComponent;

    @Autowired
    private ChannelsLanguageCache channelsLanguageCache;


    @Autowired
    private TTMessageV5ServiceImpl ttMessageV5Service;

    public void ts(Session session, String message) {
        TSControlDTO dto = JSONObject.parseObject(message, TSControlDTO.class);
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
            dto.fail(ResponseStatusEnum.SOURCE_LANG_NOT_FOUND);
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        log.info("网优 -> ts -> 请求参数：{}", message);
        cacheComponent.startInit(session, dto, dto.getSeq(), dto.getAudioFormat(), ActionEnum.getAction(dto.getAction()));
        TTControlDTO ttControlDTO = new TTControlDTO();
        ttControlDTO.setFrom(dto.getFrom());
        ttControlDTO.setTo(dto.getTo());
        ttControlDTO.setAction(dto.getAction());
        ttControlDTO.setData(dto.getData());
        ttControlDTO.setSeq(dto.getSeq());
        WsMessageBindDTO bindDTO = new WsMessageBindDTO();
        bindDTO.setDeviceTag(session.getAttribute("imei"));
        ttMessageV5Service.processMessage(session, JSON.toJSONString(ttControlDTO), bindDTO);
    }
}
