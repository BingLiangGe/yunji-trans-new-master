package cn.acheng1314.trans.websoket.v5.service.impl.asr;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.enums.AudioRateEnum;
import acheng1314.cn.util.Byte2StringUtil;
import acheng1314.cn.util.StringUtils;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.cache.ChannelCache;
import cn.acheng1314.trans.cache.ChannelsLanguageCache;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.v5.ASRControlDTO;
import cn.acheng1314.trans.entity.TransAsrLog;
import cn.acheng1314.trans.entity.TransLangChannels;
import cn.acheng1314.trans.enums.AsrOrTtsProcessEnum;
import cn.acheng1314.trans.enums.ResponseStatusEnum;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.service.ITransAsrLogService;
import cn.acheng1314.wangyou.WangYouWebSocket;
import cn.acheng1314.wangyou.WangYouWebSocketFactory;
import cn.acheng1314.wangyou.callback.WangYouAsrCallBack;
import com.alibaba.fastjson.JSON;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @Title: ASR服务
 * @Author: X-TAN
 * @Date: 2020/5/14 11:33
 */
@Slf4j
@Service
public class WangYouVoiceToTextMessageV5ServiceImpl {

    @Autowired
    private ITransAsrLogService transAsrLogService;

    @Autowired
    private ChannelCache channelCache;

    private final WangYouWebSocketFactory factory = WangYouWebSocketFactory.instance();

    private final LoadingCache<String, ASRControlDTO> resultMap = CacheBuilder.newBuilder()
            .maximumSize(4096)
            .expireAfterAccess(60, TimeUnit.SECONDS)
            .build(new CacheLoader<String, ASRControlDTO>() {
                @Override
                public ASRControlDTO load(String key) {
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

    public void processMessage(Session session, ASRControlDTO dto, WsMessageBindDTO bindDTO) {
        switch (Objects.requireNonNull(AsrOrTtsProcessEnum.getByFlag(dto.getFlag()))) {
            case start: {
                log.info("【「ASR」<->「START」】请求参数 ->"
                                + "【「ASR」<->「START」】访问用户：{},"
                                + "【「ASR」<->「START」】预选服务源为：{},"
                                + "【「ASR」<->「START」】请求参数「ControlDTO」：{}"
                                + "【「ASR」<->「START」】请求参数「WsMessageBindDTO」：{}",
                        dto.getSeq(), JSON.toJSONString(dto), JSON.toJSONString(bindDTO));
                TransLangChannels languageModel = channelsLanguageCache.getLanguageModel(dto.getFrom(), TranslatorNameEnum.WANGYOU, TranslationModeEnum.ASR);
                if (null == languageModel) {
                    dto.setCode(ResponseStatusEnum.TARGET_LANG_NOT_FOUND.getCode());
                    dto.setMsg(ResponseStatusEnum.TARGET_LANG_NOT_FOUND.getMessage());
                    session.sendText(JSON.toJSONString(dto));
                    return;
                }
                factory.getAsrWebSocket(dto.getSeq())
                        .startAsr(dto.getSeq(), null, dto.getToken(), languageModel.getLanguageCode(), languageModel.getVoiceName(), AudioFormatEnum.getEnum(dto.getFormat()), AudioRateEnum.RATE_16000, createAsrCallBack());
                resultMap.put(dto.getSeq(), dto);
                sessionMap.put(dto.getSeq(), session);
                break;
            }
            case doing: {
                if (null == sessionMap.getIfPresent(dto.getSeq())) return;
                factory.getAsrWebSocket(dto.getSeq()).sendAsr(Byte2StringUtil.hexStringToByteArray(dto.getData()));
                break;
            }
            case end: {
                logMap.put(dto.getSeq(), builder(bindDTO.getIp(), dto.getFrom(), bindDTO.getDeviceTag(), dto.getSeq()));
                log.info("【「ASR」<->「END」】翻译服务 ->【「ASR」<->「END」】访问用户Id：{}", dto.getSeq());
                WangYouWebSocket asrWebSocket = factory.getAsrWebSocket(dto.getSeq());
                if (asrWebSocket.isCanEnd()) {
                    asrWebSocket.endAsr();
                } else {
                    log.info("网优ASR,无响应。");
                    dto.setCode(ResponseStatusEnum.ASR_TRANS_FAIL.getCode());
                    dto.setMsg(ResponseStatusEnum.ASR_TRANS_FAIL.getMessage());
                    session.sendText(JSON.toJSONString(dto));
                    asrWebSocket.endCallback(dto.getSeq());
                    destroyList(dto.getSeq());
                }
                break;
            }
            default: {
                throw new IllegalStateException("不可预知的处理: " + dto.getFlag());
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
                    ASRControlDTO dto = resultMap.getIfPresent(seqTag);
                    Session session = sessionMap.getIfPresent(seqTag);
                    TransAsrLog log = logMap.getIfPresent(seqTag);
                    if (dto == null || session == null || log == null) return;
                    dto.setData(data);
                    dto.setEncrypt(Boolean.TRUE);
                    session.sendText(JSON.toJSONString(dto));
                    log.setResult(data);
                    log.setTime(System.currentTimeMillis() - log.getTime());
                    transAsrLogService.save(log);
                    destroyList(dto.getSeq());
                }
            }

            @Override
            public void asrError(String seqTag, String errorMsg) {
                log.info("网优ASR识别结果失败seq:{}, msg:{}", seqTag, errorMsg);
                ASRControlDTO dto = resultMap.getIfPresent(seqTag);
                Session session = sessionMap.getIfPresent(seqTag);
                if (dto != null && session != null) {
                    dto.setCode(ResponseStatusEnum.ASR_TRANS_FAIL.getCode());
                    dto.setMsg(ResponseStatusEnum.ASR_TRANS_FAIL.getMessage());
                    session.sendText(JSON.toJSONString(dto));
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
