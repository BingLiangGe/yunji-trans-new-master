package cn.acheng1314.trans.websoket.v2.service.impl.translate.tts;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.cache.ChannelCache;
import cn.acheng1314.trans.cache.ChannelsLanguageCache;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.dto.ws.TTSModel;
import cn.acheng1314.trans.dto.ws.TTSUrlModel;
import cn.acheng1314.trans.entity.TransLangChannels;
import cn.acheng1314.trans.entity.TransTtsLog;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.service.ITransTtsLogService;
import cn.acheng1314.trans.websoket.v2.service.IMessageV2Service;
import cn.acheng1314.wangyou.WangYouWebSocketFactory;
import cn.acheng1314.wangyou.callback.WangYouTtsCallBack;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * @Title: 网优TTS服务
 * @Author: X-TAN
 * @Date: 2020/5/14 11:33
 */
@Slf4j
@Service
public class WangYouTextToVoiceMessageV2ServiceImpl {

    @Autowired
    private ITransTtsLogService transTtsLogService;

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

    private final LoadingCache<String, TransTtsLog> logMap = CacheBuilder.newBuilder()
            .maximumSize(4096)
            .expireAfterAccess(60, TimeUnit.SECONDS)
            .build(new CacheLoader<String, TransTtsLog>() {
                @Override
                public TransTtsLog load(String key) {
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

    public void processMessage(Session session, BaseModel baseModel, WsMessageBindDTO bindDTO) {
        log.info("【「TTS」】请求参数 ->【「TTS」】访问用户：{},【「TTS」】请求参数「ControlDTO」：{}, 【「TTS」】请求参数「WsMessageBindDTO」:{}, 翻译通道：{}"
                , session.id().asLongText()
                , JSON.toJSONString(baseModel)
                , JSON.toJSONString(bindDTO)
                , TranslatorNameEnum.WANGYOU);
        TTSModel ttsModel = JSON.parseObject(baseModel.getData().toString(), TTSModel.class);
        TransLangChannels languageModel = channelsLanguageCache.getLanguageModel(ttsModel.getFromId(), TranslatorNameEnum.WANGYOU, TranslationModeEnum.TTS);
        if (null == languageModel) {
            baseModel.setCode(HttpStatus.BAD_REQUEST.value());
            baseModel.setMsg("该语言id不支持");
            session.sendText(JSON.toJSONString(baseModel));
            return;
        }
        logMap.put(baseModel.getSeq(), builder(bindDTO.getIp(), ttsModel.getFromId(), bindDTO.getDeviceTag(), baseModel.getSeq(), ttsModel.getData()));
        sessionMap.put(baseModel.getSeq(), session);
        resultMap.put(baseModel.getSeq(), baseModel);

        //通知客户端start请求
        TTSUrlModel urlModel = new TTSUrlModel();
        urlModel.setFlag(IMessageV2Service.startFlag);
        baseModel.setData(urlModel);
        session.sendText(JSONObject.toJSONString(baseModel));

        factory.getTTsWebSocket(baseModel.getSeq()).tts(baseModel.getSeq(), null, baseModel.getToken(), ttsModel.getData(), languageModel.getLanguageCode(), languageModel.getVoiceName(), createAsrCallBack());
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
    private WangYouTtsCallBack createAsrCallBack() {
        return new WangYouTtsCallBack() {
            @Override
            public void ttsResult(String seqTag, String imei, String deviceToken, String data) {
                log.info("网优TTS最终结果：seq:{}, 结果：{}", seqTag, data);
                BaseModel baseModel = resultMap.getIfPresent(seqTag);
                Session session = sessionMap.getIfPresent(seqTag);
                TransTtsLog ttsLog = logMap.getIfPresent(seqTag);
                if (baseModel == null || session == null || ttsLog == null) {
                    log.info("TTS返回出错，session:{},baseModel:{}, ttsLog:{}", session, baseModel, ttsLog);
                    return;
                }
                TTSModel ttsModel = JSONObject.parseObject(JSON.toJSONString(baseModel.getData()), TTSModel.class);
                ttsModel.setData(data);
                ttsModel.setEncrypt(Boolean.TRUE);
                ttsModel.setFlag(IMessageV2Service.endFlag);
                baseModel.setData(ttsModel);
                session.sendText(JSON.toJSONString(baseModel));
                ttsLog.setResult(data);
                ttsLog.setTime(System.currentTimeMillis() - ttsLog.getTime());
                transTtsLogService.save(ttsLog);
                destroyList(baseModel.getSeq());
            }

            @Override
            public void ttsError(String seqTag, String errorMsg) {
                log.info("网优TTS识别结果失败seq:{}, msg:{}", seqTag, errorMsg);
                BaseModel baseModel = resultMap.getIfPresent(seqTag);
                Session session = sessionMap.getIfPresent(seqTag);
                if (baseModel != null && session != null) {
                    baseModel.setCode(HttpStatus.BAD_REQUEST.value());
                    baseModel.setMsg("合成音频失败");
                    session.sendText(JSON.toJSONString(baseModel));
                }
                destroyList(seqTag);
            }
        };
    }

    /**
     * 构建tts翻译记录
     *
     * @param ip
     * @param fromId
     * @param deviceTag
     * @param seq
     * @return
     */
    private TransTtsLog builder(String ip, Integer fromId, String deviceTag, String seq, String content) {
        TransTtsLog dto = new TransTtsLog();
        dto.setChannelId(channelCache.getChannel(TranslatorNameEnum.WANGYOU).longValue());
        dto.setIp(ip);
        dto.setTime(System.currentTimeMillis());
        dto.setFromId(fromId.longValue());
        dto.setToId(fromId.longValue());
        dto.setDeviceId(deviceTag);
        dto.setSeq(seq);
        dto.setContent(content);
        dto.setToId(fromId.longValue());
        return dto;
    }
}
