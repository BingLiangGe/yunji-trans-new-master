package cn.acheng1314.trans.ats.iflytek;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.pay.utils.StringUtils;
import cn.acheng1314.trans.ats.model.AtsRequest;
import cn.acheng1314.trans.ats.model.AtsResponse;
import cn.acheng1314.trans.components.SessionMsgComponent;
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
import com.google.common.cache.*;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.validation.constraints.NotNull;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 科大讯飞服务提供者
 *
 * @author: X-TAN
 * @date: 2021-04-29 16:50
 */
@Slf4j
@Component
public class IflytekAsrWebSocketSupplier {

    private final ScheduledExecutorService scheduledExecutorService = Executors.newScheduledThreadPool(1);

    /**
     * V5缓存组件
     */
    @Autowired
    private RequestCacheComponentV5 cacheComponent;

    @Autowired
    private SessionMsgComponent sessionComponent;


    /**
     * 开放平台连接池
     */
    @Autowired
    private YunjiPoolComponent component;

    /**
     * 业务需要的基本数据
     */
    private final LoadingCache<String, IflytekAsrWebSocket> connections = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(5, TimeUnit.SECONDS)
            .removalListener((RemovalListener<String, IflytekAsrWebSocket>) notification -> notification.getValue().close())
            .build(new CacheLoader<String, IflytekAsrWebSocket>() {
                @Override
                public IflytekAsrWebSocket load(@NotNull String key) {
                    return null;
                }
            });

    /**
     * 请求对象缓存
     */
    private final LoadingCache<String, AtsResponse> dataCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(30, TimeUnit.SECONDS)
            .build(new CacheLoader<String, AtsResponse>() {
                @Override
                public AtsResponse load(@NotNull String key) {
                    return null;
                }
            });


    /**
     * 结束标识缓存
     */
    private final LoadingCache<String, String> endFlagCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(5, TimeUnit.SECONDS)
            .build(new CacheLoader<String, String>() {
                @Override
                public String load(@NotNull String key) {
                    return null;
                }
            });


    private final LoadingCache<String, Session> sessionCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(30, TimeUnit.SECONDS)
            .build(new CacheLoader<String, Session>() {
                @Override
                public Session load(@NotNull String key) {
                    return null;
                }
            });

    /**
     * 初始化定时任务
     */
    @PostConstruct
    public void scheduled() {
        scheduledExecutorService.scheduleAtFixedRate(() -> connections.asMap().values().parallelStream().forEach(IflytekAsrWebSocket::scheduled),
                0, 10, TimeUnit.MILLISECONDS);
    }


    /**
     * 初始化连接
     *
     * @param property     科大讯飞相关资源信息
     * @param request      请求实体
     * @param languageCode 语言编码
     * @return
     */
    public void initWebSocket(IflytekProperty property, AtsRequest request, String languageCode, Session session) {
        IflytekAsrWebSocket iflytekAsrWebSocket = IflytekAsrWebSocket.initWebSocket(request.getSeq(), languageCode, property, this);
        connections.put(request.getSeq(), iflytekAsrWebSocket);
        dataCache.put(request.getSeq(), request.initResponse(null));
        sessionCache.put(request.getSeq(), session);
        log.info("init  ----seq:{}", request.getSeq());
    }


    /**
     * 推送音频流
     *
     * @param seq   唯一标识
     * @param bytes 音频流
     */
    public void send(String seq, byte[] bytes) {
        log.info("科大讯飞  开始发送doing请求:byte:{}", bytes.length);
        IflytekAsrWebSocket ifPresent = connections.getIfPresent(seq);
        if (null == ifPresent) {
            throw new BusinessException("seq:" + seq + "发送数据失败, 找不到对应的连接。");
        }
        ifPresent.doing(bytes);
    }

    /**
     * 发送结束标记
     *
     * @param seq
     */
    public void sendEnd(String seq) {
        IflytekAsrWebSocket ifPresent = connections.getIfPresent(seq);
        if (null == ifPresent) {
            throw new BusinessException("seq:" + seq + "发送数据失败, 找不到对应的连接。");
        }
        ifPresent.end();
        endFlagCache.put(seq, "end");
    }

    /**
     * 推送MQ消息
     */
    public void notify(IflytekAsrResult result) {
        log.info("科大讯飞ASR识别结果，seq：{}，result：{}", result.getTag(), JSON.toJSONString(result));
        Boolean isLast = result.getType();
        //如果科大讯飞自己自动切片了不管他，继续送数据拼接返回结果。
        Boolean isEnd = null != endFlagCache.getIfPresent(result.getTag());
        if (result.getType() && !isEnd) {
            isLast = Boolean.FALSE;
        }
        AtsResponse ifPresent = dataCache.getIfPresent(result.getTag());
        if (null != ifPresent) {
            ifPresent.setIsLast(result.getType());
            ifPresent.setData(result.getText());
        }
        // 科大讯飞返回识别结束
        // 并且有上送end标记
        if (isLast && isEnd) {
            Session session = sessionCache.getIfPresent(result.getTag());
            if (session == null){
                return;
            }
            invalidate(result.getTag());
            if (StringUtils.isBlank(result.getText())){
                sessionComponent.fail(session, ResponseStatusEnum.ASR_TRANS_FAIL);
                return;
            }
            session.sendText(JSONObject.toJSONString(ifPresent));
            ts(ifPresent, session);
        }


    }

    /**
     * 给识别语音的最终结果添加翻译
     */
    private void ts(AtsResponse response, Session session) {
        if (null == response)
            return;
        response.setStep(TranslationModeEnum.TT.name());
        log.info("发起TS翻译，seq：{}，from：{}，to：{}，data：{}", response.getSeq(), response.getFrom(), response.getTo(), response.getData());
        cacheComponent.putModel(response.getSeq(), RequestCacheModelV5.builder(session, response, System.currentTimeMillis()));
        TsDTO tsDTO = new TsDTO(response.getSeq(), response.getData(), response.getFrom(), response.getTo(), AudioFormatEnum.MP3.getValue(), TtsReturnDataTypeEnum.URL.name(), ActionEnum.ts.getAction().toUpperCase());
        component.ts(tsDTO, session.getAttribute("imei"), null);
    }

    /**
     * 释放
     *
     * @param seq
     */
    private void invalidate(String seq) {
        connections.invalidate(seq);
        dataCache.invalidate(seq);
        endFlagCache.invalidate(seq);
        sessionCache.invalidate(seq);
    }

    @SneakyThrows
    public static void main(String[] args) {
        IflytekProperty property = new IflytekProperty();
        property.setAppId("5b0a73df");
        property.setAsrUrl("ws://ws-api.xfyun.cn");
        property.setAsrApiKey("18fe280605ff98e99939cab9b4586279");
        property.setAsrApiSecretKey("6854cf115c1b5e0975085dc0ebafa07d");

        IflytekAsrWebSocketSupplier supplier = new IflytekAsrWebSocketSupplier();
        supplier.scheduled();
        AtsRequest atsRequest = new AtsRequest();
        atsRequest.setAction("ATS");
        atsRequest.setFrom(122);
        atsRequest.setSeq("1234567");
        atsRequest.setDc(true);
        atsRequest.setFormat("pcm");
        atsRequest.setFlag("start");
        supplier.initWebSocket(property, atsRequest, "zh-cn", null);
        Thread.sleep(1000);
        try {
            Path path = Paths.get("/Users/apple/Desktop/音频/test.pcm");
            byte[] audioBytes = Files.readAllBytes(path);
            int filePos = 0;
            while (filePos < audioBytes.length) {
                int copyLength = Math.min(audioBytes.length - filePos, 1280);
                byte[] audio = Arrays.copyOfRange(audioBytes, filePos, filePos + copyLength);
                supplier.send(atsRequest.getSeq(), audio);
                filePos += copyLength;
                Thread.sleep(40);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        supplier.sendEnd(atsRequest.getSeq());
    }
}
