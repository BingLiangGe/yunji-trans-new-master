package cn.acheng1314.trans.websoket.v2.service.impl.translate.asr;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.enums.AudioRateEnum;
import acheng1314.cn.util.Byte2StringUtil;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.cache.ChannelCache;
import cn.acheng1314.trans.cache.ChannelsLanguageCache;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.ASRModel;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.entity.TransAsrLog;
import cn.acheng1314.trans.entity.TransLangChannels;
import cn.acheng1314.trans.enums.AsrOrTtsProcessEnum;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.service.ITransAsrLogService;
import cn.acheng1314.wangyou.WangYouWebSocket;
import cn.acheng1314.wangyou.WangYouWebSocketFactory;
import cn.acheng1314.wangyou.callback.WangYouAsrCallBack;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * @Title: ASR服务
 * @Author: X-TAN
 * @Date: 2020/5/14 11:33
 */
@Slf4j
@Service
public class WangYouVoiceToTextMessageV2ServiceImpl {

    @Autowired
    private ITransAsrLogService transAsrLogService;

    @Autowired
    private ChannelCache channelCache;

    private final WangYouWebSocketFactory factory = WangYouWebSocketFactory.instance();

    private final LoadingCache<String, BaseModel> resultMap = CacheBuilder.newBuilder()
            .maximumSize(4096)
            .expireAfterAccess(60, TimeUnit.SECONDS)
            .build(new CacheLoader<String, BaseModel>() {
                @Override
                public BaseModel load(String key) {
                    return null;
                }
            });

    private final LoadingCache<String, TransAsrLog> logMap = CacheBuilder.newBuilder()
            .maximumSize(4096)
            .expireAfterAccess(60, TimeUnit.SECONDS)
            .build(new CacheLoader<String, TransAsrLog>() {
                @Override
                public TransAsrLog load(String key) {
                    return null;
                }
            });

    private final LoadingCache<String, Session> sessionMap = CacheBuilder.newBuilder()
            .maximumSize(4096)
            .expireAfterAccess(60, TimeUnit.SECONDS)
            .build(new CacheLoader<String, Session>() {
                @Override
                public Session load(String key) {
                    return null;
                }
            });

    @Autowired
    private ChannelsLanguageCache channelsLanguageCache;

    public void processMessage(Session session, BaseModel baseModel, WsMessageBindDTO bindDTO, TranslatorNameEnum translatorName) {
        ASRModel asrModel = JSONObject.parseObject(baseModel.getData().toString(), ASRModel.class);
        asrModel.setStep(baseModel.getAction());
        switch (Objects.requireNonNull(AsrOrTtsProcessEnum.getByFlag(asrModel.getFlag()))) {
            case start: {
                log.info("【「ASR」<->「START」】请求参数 ->"
                                + "【「ASR」<->「START」】访问用户：{},"
                                + "【「ASR」<->「START」】预选服务源为：{},"
                                + "【「ASR」<->「START」】请求参数「ControlDTO」：{}"
                                + "【「ASR」<->「START」】请求参数「WsMessageBindDTO」：{}",
                        baseModel.getSeq(), translatorName, JSON.toJSONString(baseModel), JSON.toJSONString(bindDTO));
                TransLangChannels languageModel = channelsLanguageCache.getLanguageModel(asrModel.getFromId(), TranslatorNameEnum.WANGYOU, TranslationModeEnum.ASR);
                if (null == languageModel) {
                    baseModel.setCode(HttpStatus.BAD_REQUEST.value());
                    baseModel.setMsg("该语言id不存在");
                    session.sendText(JSON.toJSONString(baseModel));
                    return;
                }
                factory.getAsrWebSocket(baseModel.getSeq())
                        .startAsr(baseModel.getSeq(), null, baseModel.getToken(), languageModel.getLanguageCode(), languageModel.getVoiceName(), AudioFormatEnum.getEnum(asrModel.getAudioFormat()), AudioRateEnum.RATE_16000, createAsrCallBack());
                resultMap.put(baseModel.getSeq(), baseModel);
                sessionMap.put(baseModel.getSeq(), session);
                break;
            }
            case doing: {
                if (null == sessionMap.getIfPresent(baseModel.getSeq())) return;
                factory.getAsrWebSocket(baseModel.getSeq()).sendAsr(Byte2StringUtil.hexStringToByteArray(asrModel.getData()));
                break;
            }
            case end: {
                logMap.put(baseModel.getSeq(), builder(bindDTO.getIp(), asrModel.getFromId(), bindDTO.getDeviceTag(), baseModel.getSeq()));
                log.info("【「ASR」<->「END」】翻译服务 ->【「ASR」<->「END」】访问用户Id：{}", baseModel.getSeq());
                WangYouWebSocket asrWebSocket = factory.getAsrWebSocket(baseModel.getSeq());
                if (asrWebSocket.isCanEnd()) {
                    asrWebSocket.endAsr();
                } else {
                    log.info("网优ASR,无响应。");
                    baseModel.setCode(HttpStatus.BAD_REQUEST.value());
                    baseModel.setMsg("识别失败");
                    session.sendText(JSON.toJSONString(baseModel));
                    asrWebSocket.endCallback(baseModel.getSeq());
                    destroyList(baseModel.getSeq());
                }
                break;
            }
            default: {
                throw new IllegalStateException("不可预知的处理: " + asrModel.getFlag());
            }
        }
    }

    /**
     * 清理缓存数据
     *
     * @param opSeq
     */
    private void destroyList(String opSeq) {
        resultMap.invalidate(opSeq);
        sessionMap.invalidate(opSeq);
        logMap.invalidate(opSeq);
    }

    /**
     * 创建asr结果处理器
     */
    private WangYouAsrCallBack createAsrCallBack() {
        return new WangYouAsrCallBack() {
            @Override
            public void asrCanDoing(String seqTag, String deviceToken) {
            }

            @Override
            public void asrResult(String seqTag, String imei, String deviceToken, String data, Boolean isEnd, Integer index) {
                if (isEnd) {
                    log.info("网优ASR最终结果：seq:{}, 结果：{}", seqTag, data);
                    BaseModel baseModel = resultMap.getIfPresent(seqTag);
                    Session session = sessionMap.getIfPresent(seqTag);
                    TransAsrLog log = logMap.getIfPresent(seqTag);
                    if (baseModel == null || session == null || log == null) return;
                    ASRModel asrModel = JSONObject.parseObject(JSON.toJSONString(baseModel.getData()), ASRModel.class);
                    asrModel.setData(data);
                    asrModel.setEncrypt(Boolean.TRUE);
                    baseModel.setData(asrModel);
                    session.sendText(JSON.toJSONString(baseModel));
                    log.setResult(data);
                    log.setTime(System.currentTimeMillis() - log.getTime());
                    transAsrLogService.save(log);
                    destroyList(baseModel.getSeq());
                }
            }

            @Override
            public void asrError(String seqTag, String errorMsg) {
                log.info("网优ASR识别结果失败seq:{}, msg:{}", seqTag, errorMsg);
                BaseModel baseModel = resultMap.getIfPresent(seqTag);
                Session session = sessionMap.getIfPresent(seqTag);
                if (baseModel != null && session != null) {
                    baseModel.setCode(HttpStatus.NOT_FOUND.value());
                    baseModel.setMsg("音频识别失败");
                    session.sendText(JSON.toJSONString(baseModel));
                }
                destroyList(seqTag);
            }
        };
    }

    /**
     * 构建asr记录
     *
     * @param ip
     * @param fromId
     * @param deviceTag
     * @param seq
     * @return
     */
    private TransAsrLog builder(String ip, Integer fromId, String deviceTag, String seq) {
        TransAsrLog dto = new TransAsrLog();
        dto.setChannelId(channelCache.getChannel(TranslatorNameEnum.WANGYOU).longValue());
        dto.setIp(ip);
        dto.setTime(System.currentTimeMillis());
        dto.setFromId(fromId.longValue());
        dto.setDeviceId(deviceTag);
        dto.setSeq(seq);
        dto.setToId(fromId.longValue());
        return dto;
    }
}
