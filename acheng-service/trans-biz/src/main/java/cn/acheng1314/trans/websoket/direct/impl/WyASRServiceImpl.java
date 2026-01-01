package cn.acheng1314.trans.websoket.direct.impl;

import acheng1314.cn.enums.AudioFormatEnum;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.opus.OpusService;
import cn.acheng1314.trans.cache.ChannelsLanguageCache;
import cn.acheng1314.trans.dto.ws.v5.ASRControlDTO;
import cn.acheng1314.trans.entity.TransLangChannels;
import cn.acheng1314.trans.enums.*;
import cn.acheng1314.trans.websoket.v5.binary.model.BinaryRequest;
import cn.acheng1314.trans.websoket.direct.cache.WangYouCache;
import cn.acheng1314.trans.websoket.direct.core.WyPool;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Title: ASR服务
 * @Author: X-TAN
 * @Date: 2020/5/14 11:33
 */
@Slf4j
@Service
public class WyASRServiceImpl {

    @Autowired
    private WangYouCache cacheComponent;

    @Autowired
    private WyPool wyPool;

    @Autowired
    private ChannelsLanguageCache channelsLanguageCache;

    @Lazy
    @Autowired
    private OpusService opusService;

    public void startOrEnd(Session session, String message, String wyToken) {
        ASRControlDTO dto = JSON.parseObject(message, ASRControlDTO.class);
        switch (Objects.requireNonNull(AsrOrTtsProcessEnum.getByFlag(dto.getFlag()))) {
            case start: {
                log.info("网优 ->【「ASR」<->「START」】请求参数 ->【「ASR」<->「START」】访问用户：{},【「ASR」<->「START」】请求参数：{}【「ASR」<->「START」】请求参数[token]：{}", dto.getSeq(), JSON.toJSONString(dto), wyToken);
                ActionEnum action = ActionEnum.getAction(dto.getAction());
                if (ActionEnum.ats.equals(action) || ActionEnum.at.equals(action)) {
                    JSONObject jsonObject = JSON.parseObject(message);
                    dto.setFormat(jsonObject.getString("asrFormat"));
                }
                cacheComponent.startInit(session, dto, dto.getFormat(), dto.getSeq(), ActionEnum.getAction(dto.getAction()));
                TransLangChannels languageModel = channelsLanguageCache.getLanguageModel(dto.getFrom(), TranslatorNameEnum.WANGYOU, TranslationModeEnum.ASR);
                if (null == languageModel) {
                    dto.fail(ResponseStatusEnum.SOURCE_LANG_NOT_FOUND);
                    session.sendText(JSON.toJSONString(dto));
                    return;
                }
                if (AudioFormatEnum.OPUS.getValue().equalsIgnoreCase(dto.getFormat()))
                    dto.setFormat(AudioFormatEnum.PCM.getValue());
                wyPool.asrStart(dto.getSeq(), wyToken, languageModel.getLanguageCode(), languageModel.getVoiceName(), AudioFormatEnum.getEnum(dto.getFormat()));
                break;
            }
            case end: {
                log.info("网优 ->【「ASR」<->「END」】请求参数 ->【「ASR」<->「END」】访问用户：{},【「ASR」<->「END」】请求参数：{}", dto.getSeq(), JSON.toJSONString(dto));
                cacheComponent.refresh(session.id().asLongText());
                wyPool.endAsr(dto.getSeq());
                opusDecoderInitMap.remove(dto.getSeq());
                opusService.releaseDecoder(dto.getSeq());
                break;
            }
            default: {
                throw new IllegalStateException("不可预知的处理: " + dto.getFlag());
            }
        }
    }

    private final Map<String, Boolean> opusDecoderInitMap = new ConcurrentHashMap<>();

    /**
     * 上送数据
     *
     * @param seq
     * @param bytes
     */
    public void doing(String seq, byte[] bytes) {
        BinaryRequest request = cacheComponent.getRequest(seq);
        if (null == request) {
            cacheComponent.addBytesToFooter(seq, bytes);
            return;
        }
        ArrayList<byte[]> byteList = cacheComponent.getByteList(seq);
        if (byteList.size() > 0) {
            byteList.forEach(it -> {
                if (AudioFormatEnum.OPUS.getValue().equalsIgnoreCase(request.getFormat()) && bytes.length < 60) {
                    opusSend(request.getSeq(), it);
                    return;
                }
                wyPool.sendAsr(request.getSeq(), it);
                try {
                    Thread.sleep(5);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            });
            cacheComponent.bytesInvalidate(seq);
        }
        cacheComponent.refresh(seq);
        if (AudioFormatEnum.OPUS.getValue().equalsIgnoreCase(request.getFormat()) && bytes.length < 60) {
            opusSend(seq, bytes);
            return;
        }
        wyPool.sendAsr(seq, bytes);
    }

    private void opusSend(String seq, byte[] bytes) {
        if (!opusDecoderInitMap.containsKey(seq)) {
            opusService.initDecoder(seq);
            opusDecoderInitMap.put(seq, true);
        }
        byte[] decode = opusService.decode(seq, bytes);
        if (null != decode) wyPool.sendAsr(seq, decode);
    }

}
