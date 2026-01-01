package cn.acheng1314.trans.websoket.v2.service.impl.realtime;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.enums.AudioRateEnum;
import acheng1314.cn.util.Byte2StringUtil;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.pay.utils.StringUtils;
import cn.acheng1314.trans.cache.ChannelsLanguageCache;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.dto.ws.STNModel;
import cn.acheng1314.trans.entity.TransLangChannels;
import cn.acheng1314.trans.enums.AsrOrTtsProcessEnum;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.service.ITransDeviceConfigService;
import cn.acheng1314.trans.websoket.v2.service.IMessageV2Service;
import cn.acheng1314.wangyou.WangYouWebSocket;
import cn.acheng1314.wangyou.WangYouWebSocketFactory;
import cn.acheng1314.wangyou.callback.WangYouAsrCallBack;
import cn.acheng1314.wangyou.enums.TransModeEnum;
import cn.acheng1314.wangyou.model.WYMobileAuthDevice;
import cn.acheng1314.wangyou.model.WangYouAsrDTO;
import cn.acheng1314.wangyou.utils.WYMobileUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * @Title: 语音实时转文本服务（实时转写）
 * @Author: X-TAN
 * @Date: 2020/5/22 17:33
 */
@Slf4j
@Service
public class WangYouRealTimeTransferMessageV2ServiceImpl implements IMessageV2Service, ApplicationListener<ApplicationStartedEvent> {

    private static final String appId = "xo7yc6x";

    private static final String apiKey = "72334b64716a3453ab15965d73c25109";

    private static final String host = "http://47.244.168.160:8700/ws";

    private static final String authHost = "http://47.244.168.160:8802/requestToken";

    private final WangYouWebSocketFactory factory = WangYouWebSocketFactory.instance();

    @Autowired
    private ChannelsLanguageCache channelsLanguageCache;

    /**
     * 初始化网优ws连接数
     */
    @Override
    public void onApplicationEvent(ApplicationStartedEvent applicationStartedEvent) {
//        factory.builder(apiKey, appId, host, authHost, 20);
    }

    private final LoadingCache<String, BaseModel> resultMap = CacheBuilder.newBuilder()
            .maximumSize(4096)
            .expireAfterAccess(60, TimeUnit.SECONDS)
            .build(new CacheLoader<String, BaseModel>() {
                @Override
                public BaseModel load(String key) {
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



    public void processMessage(Session session, BaseModel baseModel, WsMessageBindDTO bindDTO) {
        STNModel stnModel = JSONObject.parseObject(baseModel.getData().toString(), STNModel.class);
        switch (Objects.requireNonNull(AsrOrTtsProcessEnum.getByFlag(stnModel.getFlag()))) {
            case start: {
                log.info("【「STN」<->「START」】请求参数 ->【「STN」<->「START」】访问tag：{},【「STN」<->「START」】请求参数「ControlDTO」：{}【「STN」<->「START」】请求参数「WsMessageBindDTO」：{}",
                        baseModel.getSeq(), JSON.toJSONString(baseModel), JSON.toJSONString(bindDTO));
                TransLangChannels languageModel = channelsLanguageCache.getLanguageModel(stnModel.getFromId(), TranslatorNameEnum.WANGYOU, TranslationModeEnum.ASR);
                if (null == languageModel) {
                    baseModel.setCode(HttpStatus.BAD_REQUEST.value());
                    baseModel.setMsg("该语言id不存在");
                    session.sendText(JSON.toJSONString(baseModel));
                    return;
                }
                factory.getAsrWebSocket(baseModel.getSeq())
                        .startAsr(baseModel.getSeq(), null, baseModel.getToken(), languageModel.getLanguageCode(), languageModel.getVoiceName(), AudioFormatEnum.PCM, AudioRateEnum.RATE_16000, createAsrCallBack());
                resultMap.put(baseModel.getSeq(), baseModel);
                sessionMap.put(baseModel.getSeq(), session);
                break;
            }
            case doing: {
                if (null == resultMap.getIfPresent(baseModel.getSeq())) {
                    baseModel.setCode(HttpStatus.BAD_REQUEST.value());
                    baseModel.setMsg("请先从start标签开始请求。");
                    session.sendText(JSON.toJSONString(baseModel));
                    return;
                }
                factory.getAsrWebSocket(baseModel.getSeq())
                        .sendAsr(Byte2StringUtil.hexStringToByteArray(stnModel.getData()));
                break;
            }
            case end: {
                log.info("【「STN」<->「END」】请求参数 ->【「STN」<->「END」】访问tag：{},【「STN」<->「END」】请求参数「ControlDTO」：{}【「STN」<->「END」】请求参数「WsMessageBindDTO」：{}", baseModel.getSeq(), JSON.toJSONString(baseModel), JSON.toJSONString(bindDTO));
                factory.getAsrWebSocket(baseModel.getSeq()).endAsr();
                break;
            }
            default:
                throw new IllegalStateException("不可预知的处理: " + stnModel.getFlag());
        }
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
                if (StringUtils.isNotBlank(imei)) {
                    try {
                        data = WYMobileUtil.decodeData(imei, appId, data, deviceToken);
                        log.info(data);
                    } catch (Exception e) {
                        log.error("网优解密失败：", e);
                    }
                }
                BaseModel baseModel = resultMap.getIfPresent(seqTag);
                STNModel stnModel = JSONObject.parseObject(JSON.toJSONString(baseModel.getData()), STNModel.class);
                stnModel.setData(data);
                stnModel.setEncrypt(Boolean.TRUE);
                stnModel.setSegId(index);
                Session session = sessionMap.getIfPresent(seqTag);
                if (!isEnd) {
                    stnModel.setFlag(doingFlag);
                    baseModel.setData(stnModel);
                    session.sendText(JSON.toJSONString(baseModel));
                }else {
                    stnModel.setFlag(endFlag);
                    baseModel.setData(stnModel);
                    session.sendText(JSON.toJSONString(baseModel));
                    resultMap.invalidate(seqTag);
                    sessionMap.invalidate(seqTag);
                }
            }
            @Override
            public void asrError(String seqTag, String errorMsg) { log.error(errorMsg); }
        };
    }
}
