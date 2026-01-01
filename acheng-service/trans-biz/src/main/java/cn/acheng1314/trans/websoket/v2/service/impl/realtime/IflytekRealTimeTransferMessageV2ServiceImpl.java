package cn.acheng1314.trans.websoket.v2.service.impl.realtime;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.enums.StnStatusEnum;
import acheng1314.cn.model.StnResultEvent;
import acheng1314.cn.util.Byte2StringUtil;
import cn.acheng1314.iflytek.socket.IflytekWebSocketService;
import cn.acheng1314.iflytek.socket.IflytekWebSocketServiceImpl;
import cn.acheng1314.natives.components.OpusComponent;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.pay.utils.StringUtils;
import cn.acheng1314.trans.cache.WebSocketServerCache;
import cn.acheng1314.trans.dto.ControlDTO;
import cn.acheng1314.trans.dto.StringMsgDTO;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.dto.ws.STNModel;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.enums.AsrOrTtsProcessEnum;
import cn.acheng1314.trans.enums.VersionTagEnum;
import cn.acheng1314.trans.enums.WebSocketServerEnum;
import cn.acheng1314.trans.websoket.v2.service.IMessageV2Service;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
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
@ConditionalOnBean({IflytekWebSocketServiceImpl.class})
public class IflytekRealTimeTransferMessageV2ServiceImpl implements IMessageV2Service, Observer {

    @Autowired
    private IflytekWebSocketService webSocketService;

    private static final String host = "ws://xfasrws.yunjivip.cn/v1/ws";

    private static final String appId = "5b0a73df";

    private static final String secretKey = "d1738a0460b4eb09ba795f84bff98c74";

    /**
     * 科大讯飞实时转写只支持中文
     */
    private static final Integer sourceLanguageId = 122;

    /**
     * 用户session缓存
     */
    private ConcurrentHashMap<String, Session> sessionMap;

    /**
     * 用户请求语言id缓存
     * Long[0] = 源语言id Long[1] = 目标语言id
     */
    private ConcurrentHashMap<String, Integer[]> languageIdMap;

    /**
     * 版本信息
     */
    private ConcurrentHashMap<String, String> versionMap;

    @Autowired
    private WebSocketServerCache webSocketServerCache;

    @PostConstruct
    public void initMap() {
        sessionMap = new ConcurrentHashMap<>();
        languageIdMap = new ConcurrentHashMap<>();
        versionMap = new ConcurrentHashMap<>();
    }

    public IflytekRealTimeTransferMessageV2ServiceImpl(@Qualifier("iflytekWebSocketServiceImpl") Observable observable) {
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
            case end: {
                log.info("【「STN」<->「END」】请求参数 ->"
                                + "【「STN」<->「END」】访问tag：{},"
                                + "【「STN」<->「END」】请求参数「ControlDTO」：{}"
                                + "【「STN」<->「END」】请求参数「WsMessageBindDTO」：{}",
                        baseModel.getSeq(), JSON.toJSONString(baseModel), JSON.toJSONString(bindDTO));
                webSocketService.end(baseModel.getSeq());
                break;
            }
            default:
                throw new IllegalStateException("不可预知的处理: " + stnModel.getFlag());
        }
    }

    /**
     * 推送
     *
     * @param baseModel
     * @param stnModel
     */
    private void send(BaseModel baseModel, STNModel stnModel) {
        try {
            byte[] data;
            //如果传入的是opus
            if (StringUtils.isBlank(stnModel.getAudioFormat()) || AudioFormatEnum.OPUS.getValue().equals(stnModel.getAudioFormat())) {
                data = OpusComponent.decode(Byte2StringUtil.hexStringToByteArray(stnModel.getData()));
            } else {
                data = Byte2StringUtil.hexStringToByteArray(stnModel.getData());
            }
            webSocketService.sendBinary(baseModel.getSeq(), data);
        } catch (Exception e) {
            Session session = sessionMap.get(baseModel.getSeq());
            if (session != null) {
                baseModel.setCode(HttpStatus.BAD_REQUEST.value());
                sendTxt(baseModel, session);
                session.close();
            }
            remove(baseModel.getSeq());
        }
    }

    /**
     * start与有道websocket建立连接
     *
     * @param session
     * @param dto
     */
    @SneakyThrows
    private void initWebSocket(Session session, BaseModel dto, STNModel stnModel) {
        String tag = dto.getSeq();
        boolean iflytekSupport = sourceLanguageId == stnModel.getFromId().intValue();
        //如果不支持
        if (!iflytekSupport) {
            log.info("科大讯飞实时转写 -> 转写语言不支持,fromId：{}", stnModel.getFromId());
            dto.setCode(HttpStatus.BAD_REQUEST.value());
            sendTxt(dto, session);
            return;
        }
        //创建WebSocket连接
        Boolean createWs = webSocketService.createWs(tag, host, appId, secretKey);
        //创建失败
        if (Boolean.FALSE.equals(createWs)) {
            log.info("科大讯飞实时转写 -> 创建转写连接失败,tag：{}", tag);
            dto.setCode(HttpStatus.BAD_REQUEST.value());
            sendTxt(dto, session);
            return;
        }
        sessionMap.put(tag, session);
        initLanguageIdsMap(tag, stnModel);
        sendTxt(dto, session);
    }

    /**
     * 缓存语言ids
     *
     * @param tag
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

        Session session = sessionMap.get(stnResultEvent.getTag());
        if (null == session) {
            log.info("翻译服务 -> Stn模块：用户无效！");
            remove(stnResultEvent.getTag());
            return;
        }
        if (stnResultEvent.getStatus().equals(StnStatusEnum.ERROR)) {
            return;
        }

        Integer[] ids = languageIdMap.get(stnResultEvent.getTag());

        STNModel stnModel = convertSTNDTO(stnResultEvent, ids);

        BaseModel dto = convertDto(stnResultEvent, stnModel);

        //如果连接不是活跃状态，退出连接并且通知客户端
        if (!session.isActive()) {
            remove(stnResultEvent.getTag());
            stnModel.setFlag(endFlag);
            dto = convertDto(stnResultEvent, stnModel);
            dto.setCode(HttpStatus.BAD_REQUEST.value());
            sendTxt(dto, session);
            return;
        }
        //正常推送结束，回收socket
        if (stnResultEvent.getStatus().equals(StnStatusEnum.END)) {
            remove(stnResultEvent.getTag());
            stnModel.setFlag(endFlag);
            dto = convertDto(stnResultEvent, stnModel);
            sendTxt(dto, session);
            return;
        }
        sendTxt(dto, session);
    }

    /**
     * @param tag
     */
    private void remove(String tag) {
        sessionMap.remove(tag);
        languageIdMap.remove(tag);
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

        STNModel stnModel = JSONObject.parseObject(JSONObject.toJSONString(baseModel.getData()), STNModel.class);

        StringMsgDTO msgDTO = StringMsgDTO.builder()
                .segId(stnModel.getSegId())
                .data(stnModel.getData())
                .partial(stnModel.getPartial())
                .fromId(stnModel.getFromId().longValue())
                .toId(stnModel.getToId().longValue())
                .build();
        log.info("科大讯飞实时转写 -> 转写结果:{}", JSON.toJSONString(msgDTO));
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
