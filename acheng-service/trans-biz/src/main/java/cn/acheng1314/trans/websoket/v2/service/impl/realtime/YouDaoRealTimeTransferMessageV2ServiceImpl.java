package cn.acheng1314.trans.websoket.v2.service.impl.realtime;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.enums.StnStatusEnum;
import acheng1314.cn.model.StnResultEvent;
import acheng1314.cn.util.Byte2StringUtil;
import cn.acheng1314.natives.components.OpusComponent;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.pay.utils.StringUtils;
import cn.acheng1314.trans.cache.WebSocketServerCache;
import cn.acheng1314.trans.dto.ControlDTO;
import cn.acheng1314.trans.dto.StringMsgDTO;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.dto.ws.STNModel;
import cn.acheng1314.trans.entity.TransLangStnYouDao;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.enums.AsrOrTtsProcessEnum;
import cn.acheng1314.trans.enums.VersionTagEnum;
import cn.acheng1314.trans.enums.WebSocketServerEnum;
import cn.acheng1314.trans.mapper.TransLangStnYouDaoMapper;
import cn.acheng1314.trans.websoket.v2.service.IMessageV2Service;
import cn.acheng1314.youdao.service.IWebSocketService;
import cn.acheng1314.youdao.service.impl.WebSocketServiceImpl;
import acheng1314.cn.util.WavUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Objects;
import java.util.Observable;
import java.util.Observer;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Title: 语音实时转文本服务（实时转写）
 * @Author: X-TAN
 * @Date: 2020/5/22 17:33
 */
@Slf4j
@Service
@ConditionalOnBean({WebSocketServiceImpl.class})
public class YouDaoRealTimeTransferMessageV2ServiceImpl implements IMessageV2Service, Observer {

    @Autowired
    private TransLangStnYouDaoMapper rttYouDaoMapper;

    @Autowired
    private IWebSocketService webSocketService;

    /**
     * 版本信息
     */
    private ConcurrentHashMap<String, String> versionMap;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private static final String host = "wss://openapi.youdao.com/stream_speech_trans";

    private static final String appKey = "2dd8e49576799825";

    private static final String appSecret = "p93Z1jhAVEAUiQ3fTob4U5RMeVt7Y6RH";

    /**
     * 用户session缓存
     */
    private ConcurrentHashMap<String, Session> sessionMap;

    /**
     * 用户请求语言id缓存
     * Long[0] = 源语言id Long[1] = 目标语言id
     */
    private ConcurrentHashMap<String, Integer[]> languageIdMap;

    @Autowired
    private WebSocketServerCache webSocketServerCache;

    @PostConstruct
    public void initMap() {
        languageIdMap = new ConcurrentHashMap<>();
        sessionMap = new ConcurrentHashMap<>();
        versionMap = new ConcurrentHashMap<>();
    }

    public YouDaoRealTimeTransferMessageV2ServiceImpl(@Qualifier("webSocketServiceImpl") Observable observable) {
        observable.addObserver(this);
    }

    @Override
    public void processMessage(Session session, BaseModel baseModel, WsMessageBindDTO bindDTO) {
        STNModel stnModel = JSONObject.parseObject(baseModel.getData().toString(), STNModel.class);
        versionMap.put(baseModel.getSeq(), bindDTO.getVersion());
        switch (Objects.requireNonNull(AsrOrTtsProcessEnum.getByFlag(stnModel.getFlag()))) {
            case start: {
                initWebSocket(session, baseModel, stnModel);
                log.info("【「STN」<->「START」】请求参数 ->"
                                + "【「STN」<->「START」】访问tag：{},"
                                + "【「STN」<->「START」】请求参数「ControlDTO」：{}"
                                + "【「STN」<->「START」】请求参数「WsMessageBindDTO」：{}",
                        baseModel.getSeq(), JSON.toJSONString(baseModel), JSON.toJSONString(bindDTO));
                break;
            }
            case doing: {
                send(baseModel, stnModel);
                break;
            }
            case end:
                log.info("【「STN」<->「END」】请求参数 ->"
                                + "【「STN」<->「END」】访问tag：{},"
                                + "【「STN」<->「END」】请求参数「ControlDTO」：{}"
                                + "【「STN」<->「END」】请求参数「WsMessageBindDTO」：{}",
                        baseModel.getSeq(), JSON.toJSONString(baseModel), JSON.toJSONString(bindDTO));
                webSocketService.end(baseModel.getSeq());
                break;
            default:
                throw new IllegalStateException("不可预知的处理: " + stnModel.getFlag());
        }
    }

    /**
     * 推送
     *
     * @param dto
     */
    private void send(BaseModel dto, STNModel stnModel) {
        String tag = dto.getSeq();
        try {
            byte[] data;
            //如果传入的是opus
            if (StringUtils.isBlank(stnModel.getAudioFormat()) || AudioFormatEnum.OPUS.getValue().equals(stnModel.getAudioFormat())) {
                data = OpusComponent.decode(Byte2StringUtil.hexStringToByteArray(stnModel.getData()));
            } else {
                data = Byte2StringUtil.hexStringToByteArray(stnModel.getData());
            }
            webSocketService.sendBinary(tag, data);
        } catch (Exception e) {
            Session session = sessionMap.get(tag);
            if (session != null) {
                dto.setCode(HttpStatus.BAD_REQUEST.value());
                sendTxt(dto, session);
                session.close();
            }
            remove(tag);
        }
    }

    /**
     * start与有道websocket建立连接
     *
     * @param session
     * @param baseModel
     */
    @SneakyThrows
    private void initWebSocket(Session session, BaseModel baseModel, STNModel stnModel) {
        String tag = baseModel.getSeq();
        TransLangStnYouDao sourceSupport = rttYouDaoMapper.selectById(stnModel.getFromId());
        TransLangStnYouDao targetSupport = rttYouDaoMapper.selectById(stnModel.getToId());
        /*
         * 如果不支持
         */
        if (null == sourceSupport || null == targetSupport) {
            baseModel.setCode(HttpStatus.BAD_REQUEST.value());
            sendTxt(baseModel, session);
            return;
        }
        //如果是中文切换成中英混合
//        if ("zh-CHS".equals(sourceSupport.getLangCode())) {
//            sourceSupport.setLangCode("enzh");
//        }
        //创建WebSocket连接
        Boolean createWs = webSocketService.createWs(tag, host, appKey, appSecret, sourceSupport.getLangCode(), targetSupport.getLangCode());
        //创建失败
        if (Boolean.FALSE.equals(createWs)) {
            baseModel.setCode(HttpStatus.BAD_REQUEST.value());
            sendTxt(baseModel, session);
            return;
        }
        webSocketService.sendBinary(tag, WavUtil.buildWavHeader());
        sessionMap.put(tag, session);
        initLanguageIdsMap(tag, stnModel);
        sendTxt(baseModel, session);
    }

    /**
     * 缓存语言ids
     *
     * @param tag
     * @param stnModel
     */
    private void initLanguageIdsMap(String tag, STNModel stnModel) {
        Integer[] languageIds = new Integer[2];
        languageIds[0] = stnModel.getFromId();
        languageIds[1] = stnModel.getToId();
        languageIdMap.put(tag, languageIds);
    }

    /**
     * 推送结果
     *
     * @param observable
     * @param arg
     */
    @Override
    public void update(Observable observable, Object arg) {
        StnResultEvent stnResultEvent = (StnResultEvent) arg;
        if (stnResultEvent.getStatus().equals(StnStatusEnum.ERROR)) {
            return;
        }

        Session session = sessionMap.get(stnResultEvent.getTag());
        if (null == session) {
            log.info("翻译服务 -> Stn模块：用户无效！");
            remove(stnResultEvent.getTag());
            return;
        }

        Integer[] ids = languageIdMap.get(stnResultEvent.getTag());

        STNModel stnServerModel = convertSTNDTO(stnResultEvent, ids);

        BaseModel dto = convertDto(stnResultEvent, stnServerModel);

        //如果连接不是活跃状态，退出连接并且通知客户端
        if (!session.isActive()) {
            remove(stnResultEvent.getTag());
            stnServerModel.setFlag(endFlag);
            dto = convertDto(stnResultEvent, stnServerModel);
            dto.setCode(HttpStatus.BAD_REQUEST.value());
            sendTxt(dto, session);
            return;
        }
        //正常推送结束，回收socket
        if (stnResultEvent.getStatus().equals(StnStatusEnum.END)) {
            remove(stnResultEvent.getTag());
            stnServerModel.setFlag(endFlag);
            dto = convertDto(stnResultEvent, stnServerModel);
            sendTxt(dto, session);
            return;
        }
        sendTxt(dto, session);
    }

    /**
     * @param tag
     */
    private void remove(String tag) {
        languageIdMap.remove(tag);
        sessionMap.remove(tag);
        webSocketService.remove(tag);
    }

    /**
     * 封装返回的dto
     *
     * @param stnResultEvent
     * @return
     */
    private BaseModel convertDto(StnResultEvent stnResultEvent, STNModel stnModel) {
        return BaseModel.builder()
                .action(webSocketServerCache.getServer(WebSocketServerEnum.stn))
                .code(HttpStatus.OK.value())
                .seq(stnResultEvent.getTag())
                .data(stnModel)
                .build();
    }

    private STNModel convertSTNDTO(StnResultEvent stnResultEvent, Integer[] ids) {
        log.info("观察者：{}", JSON.toJSONString(stnResultEvent));
        return STNModel.builder()
                .segId(stnResultEvent.getSegId())
                .data(stnResultEvent.getSource())
                .aim(stnResultEvent.getAim())
                .partial(stnResultEvent.getPartial())
                .flag(doingFlag)
                .fromId(ids[0])
                .toId(ids[1])
                .build();
    }

    private ControlDTO convertControlDto(BaseModel baseModel) {
        STNModel stnModel = JSONObject.parseObject(baseModel.getData().toString(), STNModel.class);

        StringMsgDTO msgDTO = StringMsgDTO.builder()
                .segId(stnModel.getSegId())
                .data(stnModel.getData())
                .partial(stnModel.getPartial())
                .fromId(stnModel.getFromId().longValue())
                .toId(stnModel.getToId().longValue())
                .build();
        return ControlDTO.builder().action(ActionEnum.stn.getAction())
                .code(baseModel.getCode())
                .flag(stnModel.getFlag())
                .method("response")
                .seq(baseModel.getSeq())
                .data(msgDTO)
                .build();
    }


    private void sendTxt(BaseModel baseModel, Session session) {
        String version = versionMap.get(baseModel.getSeq());
        String result;
        if (version.equals(VersionTagEnum.version.getTag())) {
            result = JSON.toJSONString(baseModel);
        } else {
            result = JSON.toJSONString(convertControlDto(baseModel));
        }
        session.sendText(result);
    }
}
