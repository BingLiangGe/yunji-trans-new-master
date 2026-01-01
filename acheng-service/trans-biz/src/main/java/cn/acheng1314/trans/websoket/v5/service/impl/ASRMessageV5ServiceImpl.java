package cn.acheng1314.trans.websoket.v5.service.impl;

import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.pay.utils.StringUtils;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.v5.ASRControlDTO;
import cn.acheng1314.trans.enums.ResponseStatusEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.translation.TranslatorElection;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheComponentV5;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheModelV5;
import cn.acheng1314.trans.websoket.v5.service.IMessageV5Service;
import cn.acheng1314.trans.websoket.v5.service.impl.asr.PlainVoiceToTextMessageV5ServiceImpl;
import cn.acheng1314.trans.websoket.v5.service.impl.asr.WangYouVoiceToTextMessageV5ServiceImpl;
import com.alibaba.fastjson.JSON;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class ASRMessageV5ServiceImpl implements IMessageV5Service {

    @Autowired
    private WangYouVoiceToTextMessageV5ServiceImpl wsVoiceToTextMessageV5Service;

    @Autowired
    private PlainVoiceToTextMessageV5ServiceImpl plainVoiceToTextMessageV5Service;

    @Override
    public void processMessage(Session session, String message, WsMessageBindDTO bindDTO) {
        ASRControlDTO dto = JSON.parseObject(message, ASRControlDTO.class);
        if (org.apache.commons.lang3.StringUtils.isBlank(dto.getSeq())) {
            dto.fail(ResponseStatusEnum.SEQ_NOT_BLANK);
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (org.apache.commons.lang3.StringUtils.isBlank(dto.getFlag())) {
            dto.fail(ResponseStatusEnum.FLAG_NOT_BLANK);
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        try {
            //如果是最后一个请求则回收翻译者
            if (StringUtils.isNotBlank(dto.getToken())) {
                wsVoiceToTextMessageV5Service.processMessage(session, dto, bindDTO);
            } else {
                plainVoiceToTextMessageV5Service.processMessage(session, dto, bindDTO);
            }
        } catch (BusinessException e) {
            log.info("", e);
            dto.fail(ResponseStatusEnum.TRANS_SERVER_NOT_FOUND);
            session.sendText(JSON.toJSONString(dto));
        }
    }
}
