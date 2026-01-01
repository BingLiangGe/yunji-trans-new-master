package cn.acheng1314.xiaoniu.wangyou;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.enums.AudioRateEnum;
import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.exceptions.ValidFailedException;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.xiaoniu.model.AsrRequest;
import cn.acheng1314.xiaoniu.model.AsrResponse;
import cn.acheng1314.xiaoniu.wangyou.model.AuthRequest;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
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
    private AsrResponse response;

    /**
     * 应用id
     */
    private String appId;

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
    private String sdkType;

    /**
     * ws连接对象
     */
    private WebSocket webSocket;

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
            if (null != response) {
                response.setData(null);
                response.setStatus(Boolean.FALSE);
                session.sendText(JSON.toJSONString(response));
            }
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
                if (null != response) {
                    response.setStatus(Boolean.TRUE);
                    session.sendText(JSON.toJSONString(response));
                }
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
        this.webSocket.close(1001, "退出连接");
        this.webSocket = null;
    }


    /**
     * 初始化
     *
     * @param request   认证请求实体
     * @param session   客户端管道
     * @param appId     应用id
     * @param apiKey    api秘钥
     * @param url       ws链接地址
     * @param tokenHost token认证地址
     * @return
     */
    @SneakyThrows
    public static WangYouSubscriber init(AuthRequest request, Session session, String appId, String apiKey, String url, String tokenHost) {
        WangYouSubscriber wangYouSubscriber = new WangYouSubscriber();
        wangYouSubscriber.session = session;
        wangYouSubscriber.apiKey = apiKey;
        wangYouSubscriber.token = WangYouUtil.requestToken(request, appId, tokenHost);
        wangYouSubscriber.appId = appId;
        wangYouSubscriber.imei = request.getImei();
        wangYouSubscriber.url = url;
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
    public void start(AsrRequest dto) {
        checkConnected();
        this.response = dto.initResponse();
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
        paramsJson.put("language", "cmn-Hans-CN");//en-US  cmn-Hans-CN
        paramsJson.put("dialect", "");//方言标识 //cantonese
        paramsJson.put("encoding", audioType); //1 pcm  6 opus_ogg
        paramsJson.put("sampleRate", AudioRateEnum.RATE_16000.getRate());

        JSONObject content = new JSONObject();
        content.put("action", "startAsr");
        content.put("token", token);
        content.put("params", paramsJson);
        log.info("start:{}", content.toJSONString());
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
        log.info("end:{}", content.toJSONString());
        this.webSocket.send(content.toJSONString());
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
                this.response.setData(jsonObject.getString("result"));
                this.response.setDc(1 == messageInfo.getIsLast());
                log.info("网优ASR -> success -> 推送客户端结果：{}", JSON.toJSONString(this.response));
                if (session.isActive()) session.sendText(JSON.toJSONString(this.response));
                this.response.setData(null);
            } else {
                log.info("网优ASR -> fail -> 结果：{}", JSON.toJSONString(messageInfo));
            }
        } catch (Exception e) {
            log.error("回调消息异常：", e);
        }
    }
}
