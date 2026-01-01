package cn.acheng1314.trans.ats.wangyou;

import acheng1314.cn.constants.AuthSignTypeEnum;
import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.enums.AudioRateEnum;
import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.exceptions.ValidFailedException;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.ats.model.AtsRequest;
import cn.acheng1314.trans.ats.model.AtsResponse;
import cn.acheng1314.trans.components.YunjiPoolComponent;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.enums.ResponseStatusEnum;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TtsReturnDataTypeEnum;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheComponentV5;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheModelV5;
import cn.acheng1314.yunji.bean.TsDTO;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import okhttp3.WebSocket;
import okio.ByteString;

import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class WangYouSubscriber implements Subscriber {

    /**
     * 网优token
     */
    private String token;

    /**
     * 网优Imei
     */
    private String imei;

    /**
     * 客户端通道id
     */
    private Session session;

    /**
     * Response Model
     */
    private AtsResponse response;

    /**
     * 应用id
     */
    private String appId;

    /**
     * 开放平台连接池
     */
    private YunjiPoolComponent component;

    /**
     * V5缓存组件
     */
    private RequestCacheComponentV5 cacheComponent;

    /**
     * ws是否已经连接 1-已连接，0-未连接 2-连接中
     */
    private AtomicInteger connected = new AtomicInteger(0);

    /**
     * 连接秘钥
     */
    private String apiKey;

    /**
     * 连接地址
     */
    private String url;

    /**
     * 客户端标识
     */
    private String client;

    /**
     * sdk类型 mobile-代表了client为手机号，device-代表了client为设备号
     */
    private AuthSignTypeEnum sdkType;

    /**
     * ws连接对象
     */
    private WebSocket webSocket;

    /**
     * 是否需要最终的结果 true-需要，false-不需要
     */
    private Boolean dc;

    public String getImei() {
        return this.imei;
    }

    public AuthSignTypeEnum getSdkType() {
        return sdkType;
    }

    private WangYouSubscriber() {
    }

    /**
     * 与网优连接的状态判断与打印
     *
     * @param status 连接状态 等效于 connected参数
     * @param code   连接退出的code
     * @param reason 连接退出或者出现异常的原因
     */
    protected void isConnected(int status, int code, String reason) {
        if (1 == status) {
            log.info("client：{}，sdkType：{}，创建与网优的连接成功！", client, sdkType);
            return;
        }

        if (0 == status && null == connected) {
            log.error("client：{}，sdkType：{}，连接退出！", client, sdkType);
            return;
        }

        if (0 == status && connected.compareAndSet(1, status)) {
            log.error("client：{}，sdkType：{}，与网优的连接断开！code：{}，退出原因为：{}", client, sdkType, code, reason);
            if(this.response != null) session.sendText(response.connectionRefund().toJSONString());
            checkConnected();
        }
    }

    /**
     * 判断是否连接已经丢失，如果已经丢失则重新建立连接
     */
    private void checkConnected() {
        if (0 == connected.get() && connected.compareAndSet(0, 1)) {
            if (this.webSocket != null) {
                this.webSocket.cancel();
                this.webSocket = null;
            }
            try {
                this.webSocket = WangYouUtil.initWs(appId, apiKey, url, new WangYouWebSocketListener(this));
                if(this.response != null) session.sendText(response.connected().toJSONString());
            } catch (Exception e) {
                connected.set(0);
                log.error("网优ws -> 异常：", e);
                throw new BusinessException("网优连接丢失！");
            }
        }
    }

    /**
     * 正常销毁连接
     */
    protected void close() {
        this.response = null;
        this.session = null;
        this.token = null;
        this.imei = null;
        this.url = null;
        this.apiKey = null;
        this.appId = null;
        this.connected = null;
        this.webSocket.close(1001, "连接断开");
        this.webSocket = null;
    }


    /**
     * 初始化
     *
     * @param imei    网优认证编号
     * @param token   网优认证token
     * @param session 客户端管道
     * @param appId   应用id
     * @param apiKey  api秘钥
     * @param url     ws链接地址
     * @return
     */
    public static WangYouSubscriber init(String imei, String token, Session session, String appId, String apiKey, String url, YunjiPoolComponent component, RequestCacheComponentV5 cacheComponent) {
        WangYouSubscriber wangYouSubscriber = new WangYouSubscriber();
        wangYouSubscriber.token = token;
        wangYouSubscriber.session = session;
        wangYouSubscriber.apiKey = apiKey;
        wangYouSubscriber.appId = appId;
        wangYouSubscriber.imei = imei;
        wangYouSubscriber.url = url;
        wangYouSubscriber.component = component;
        wangYouSubscriber.cacheComponent = cacheComponent;
        wangYouSubscriber.client = session.getAttribute("imei");
        wangYouSubscriber.sdkType = session.getAttribute("sdkType");
        wangYouSubscriber.checkConnected();
        return wangYouSubscriber;
    }

    /**
     * 开始 asr
     *
     * @param dto
     */
    public void start(AtsRequest dto, String languageCode, String dialect) {
        this.dc = dto.getDc();
        this.response = dto.initResponse(this.response);
        checkConnected();
        AudioFormatEnum anEnum = AudioFormatEnum.getEnum(dto.getFormat());
        int audioType;
        switch (anEnum) {
            case PCM: {
                audioType = 1;
            }
            break;
            case OPUS_OGG: {
                audioType = 6;
            }
            break;
            default:
                throw new ValidFailedException(String.format("audio type %s not supported!", dto.getFormat()));
        }
        JSONObject paramsJson = new JSONObject();
        paramsJson.put("language", languageCode);//en-US  cmn-Hans-CN
        paramsJson.put("dialect", dialect);//方言标识 //cantonese
        paramsJson.put("encoding", audioType); //1 pcm  6 opus_ogg
        paramsJson.put("sampleRate", AudioRateEnum.RATE_16000.getRate());

        JSONObject content = new JSONObject();
        content.put("action", "startAsr");
        content.put("token", token);
        content.put("params", paramsJson);
        this.webSocket.send(content.toJSONString());
    }

    /**
     * 上送数据
     */
    public void send(byte[] bytes) {
        this.webSocket.send(ByteString.of(ByteBuffer.wrap(bytes)));
    }

    /**
     * 结束拾音
     */
    public void end() {
        JSONObject content = new JSONObject();
        content.put("action", "endAsr");
        content.put("token", this.token);
        this.webSocket.send(content.toJSONString());
    }

    /**
     * 给识别语音的最终结果添加翻译
     */
    private void ts() {
        response.setStep(TranslationModeEnum.TT.name());
        log.info("发起TS翻译，seq：{}，from：{}，to：{}，data：{}", response.getData(), response.getFrom(), response.getTo(), response.getData());
        cacheComponent.putModel(response.getSeq(), RequestCacheModelV5.builder(session, response, System.currentTimeMillis()));
        TsDTO tsDTO = new TsDTO(response.getSeq(), response.getData(), response.getFrom(), response.getTo(), AudioFormatEnum.MP3.getValue(), TtsReturnDataTypeEnum.URL.name(), ActionEnum.ts.getAction().toUpperCase());
        component.ts(tsDTO, client, null);
    }

    /**
     * 订阅返回信息
     *
     * @param messageInfo
     */
    @Override
    public void subscribe(MessageInfo messageInfo) {
        try {
            if (messageInfo.isSuccess()) {
                JSONObject jsonObject = JSON.parseObject(WangYouUtil.decodeData(imei, appId, messageInfo.getData()));
                this.response.success(1 == messageInfo.getIsLast(), jsonObject.getString("result"));
                log.info("网优ASR -> success -> 推送客户端结果：{}", JSON.toJSONString(this.response));
                //如果客户端需要中间结果
                if (Boolean.TRUE.equals(dc)) {
                    session.sendText(this.response.toJSONString());
                    if (1 == messageInfo.getIsLast()) ts();
                    return;
                }
                if (Boolean.FALSE.equals(dc) && 1 == messageInfo.getIsLast()) {
                    session.sendText(this.response.toJSONString());
                    ts();
                }
            } else {
                if (session.isActive()) session.sendText(this.response.fail(ResponseStatusEnum.ASR_TRANS_FAIL).toJSONString());
                log.info("网优ASR -> fail -> 结果：{}", JSON.toJSONString(messageInfo));
            }
        } catch (Exception e) {
            if (session.isActive()) session.sendText(this.response.fail(ResponseStatusEnum.SERVER_ERROR).toJSONString());
            log.error("回调消息异常：", e);
        }
    }
}
