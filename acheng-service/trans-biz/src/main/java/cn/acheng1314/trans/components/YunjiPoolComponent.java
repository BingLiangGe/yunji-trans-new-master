package cn.acheng1314.trans.components;

import cn.acheng1314.trans.cache.listener.base.Listen;
import cn.acheng1314.trans.cache.listener.base.ListenPrefix;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.dto.ws.TTModel;
import cn.acheng1314.trans.websoket.v1.ResponseSendV1;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheComponentV5;
import cn.acheng1314.trans.websoket.v5.service.ResponseFactory;
import cn.acheng1314.yunji.auth.AuthUtil;
import cn.acheng1314.yunji.bean.*;
import cn.acheng1314.yunji.pool.PoolAction;
import cn.acheng1314.yunji.pool.YunjiWsPool;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.cache.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class YunjiPoolComponent implements RemovalListener<String, String> {

    @Autowired
    private YunjiProperty property;

    @Autowired
    private ResponseSendV1 responseSendV1;

    @Autowired
    private RequestCacheComponentV5 requestCacheComponentV5;

    @Lazy
    @Autowired
    private ResponseFactory responseFactory;

    private PoolAction yunjiAtsPool;

    private PoolAction yunjiJuHePool;

    private PoolAction yunjiRasrPool;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private final String YJOpenApiAuthKey = "YJ_OPEN_API_AUTH";

    private final String YJOpenApiAuthKeyLock = "YJ_OPEN_API_AUTH_LOCK";

    private final Long YJOpenApiAuthKeyExpiresTime = 15 * 24 * 60 * 60L; //(S)

    private final LoadingCache<String, String> seqCacheDevice = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(10, TimeUnit.SECONDS)
            .removalListener(this)
            .build(new CacheLoader<String, String>() {
                @Override
                public String load(@NotNull String key) {
                    return null;
                }
            });
    private final LoadingCache<String, String> seqCacheDevice2 = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(10, TimeUnit.SECONDS)
            .removalListener(this)
            .build(new CacheLoader<String, String>() {
                @Override
                public String load(@NotNull String key) {
                    return null;
                }
            });

    private final LoadingCache<String, JSONObject> languageCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(10, TimeUnit.SECONDS)
            .build(new CacheLoader<String, JSONObject>() {
                @Override
                public JSONObject load(String s) throws Exception {
                    return null;
                }
            });

    @Qualifier("poolExecutor")
    @Autowired
    private Executor poolExecutor;

    @Bean
    public Executor poolExecutor() {
        return poolExecutor = new ThreadPoolExecutor(property.getCorePoolSize(),
                property.getMaximumPoolSize(),
                property.getKeepAliveTime(),
                TimeUnit.SECONDS,
                new SynchronousQueue<>());
    }

    /**
     * seq -> dto
     * 已经停止维护，请更新至新版本
     */
    @Deprecated
    public final LoadingCache<String, String> seqTransTtDtoCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(10, TimeUnit.SECONDS)
            .build(new CacheLoader<String, String>() {
                @Override
                public String load(String key) {
                    return null;
                }
            });

    @Deprecated
    private String trans_ttResponse(JSONObject object, BaseModel dto) {
        TTModel model = JSON.parseObject(JSON.toJSONString(dto.getData()), TTModel.class);
        if (HttpStatus.OK.value() == object.getInteger("code")) {
            model.setData(object.getString("data"));
            dto.setData(model);
        }
        dto.setCode(object.getInteger("code"));
        dto.setMsg(object.getString("msg"));
        return JSON.toJSONString(dto);
    }

    private void update(Object msg) {
        poolExecutor.execute(() -> {
            log.info("[云集翻译平台] -> 回调 -> {}", msg);
            String jsonStr = msg.toString();
            JSONObject object = JSONObject.parseObject(jsonStr);
            String seq = object.getString("seq");
            String device = seqCacheDevice.getIfPresent(seq);
            String ext = object.getString("ext");
            if (StringUtils.isNotBlank(ext)) {
                seq = ext;
            }
            if (requestCacheComponentV5.isV5Request(seq)) {
                //获取类型进行路由
                JSONObject response = JSON.parseObject(jsonStr);
                String action = response.getString("action");
                if (StringUtils.isBlank(action)) return;
                responseFactory.getService(action).responseSend(seq, jsonStr);
                return;
            }
            //------------如果是trans_tt请求则包装返回-------------
            String transTtDtoJson = seqTransTtDtoCache.getIfPresent(seq);
            if (StringUtils.isNotBlank(transTtDtoJson))
                jsonStr = trans_ttResponse(object, JSON.parseObject(transTtDtoJson, BaseModel.class));
            responseSendV1.response(jsonStr, seq, device, seqCacheDevice2.getIfPresent(seq));
        });
    }

    /**
     * 授权失效通知事件
     * 刷新远程token
     *
     * @param key
     */
    @Listen(YJOpenApiAuthKey)
    public void authExpires(String key) {
        log.info("开放平台token失效，重新拉取授权信息。");
        redisTemplate.execute((RedisCallback<Object>) redisConnection -> {
            byte[] lockKey = YJOpenApiAuthKeyLock.getBytes(StandardCharsets.UTF_8);
            Boolean lock = redisConnection.setNX(lockKey, "".getBytes());
            if (Boolean.TRUE.equals(lock)) {
                AuthResult.AuthDataBean authDataBean = AuthUtil.auth(property.getAuthUrl(), property.getAppId(), property.getSecretKey());
                redisTemplate.opsForValue().set(YJOpenApiAuthKey, authDataBean, YJOpenApiAuthKeyExpiresTime, TimeUnit.SECONDS);
                yunjiAtsPool.refreshAuth(authDataBean);
                yunjiJuHePool.refreshAuth(authDataBean);
                yunjiRasrPool.refreshAuth(authDataBean);
                redisConnection.expire(lockKey, 60L);
            }
            return lock;
        });
    }

    @PostConstruct
    public void init() {
        log.info("加载云集翻译平台连接池配置参数：{}", JSON.toJSONString(property));
        //获取开放平台token
        AuthResult.AuthDataBean auth = (AuthResult.AuthDataBean) Optional
                .ofNullable(redisTemplate.opsForValue().get(YJOpenApiAuthKey))
                .orElseGet(() -> {
                    AuthResult.AuthDataBean authDataBean = AuthUtil.auth(property.getAuthUrl(), property.getAppId(), property.getSecretKey());
                    redisTemplate.opsForValue().set(YJOpenApiAuthKey, authDataBean, YJOpenApiAuthKeyExpiresTime, TimeUnit.SECONDS);
                    return authDataBean;
                });
        //初始化连接池
        yunjiAtsPool = createPool(WsUrlSuffixEnum.ATS, auth);
        yunjiJuHePool = createPool(WsUrlSuffixEnum.JH, auth);
        yunjiRasrPool = createPool(WsUrlSuffixEnum.RASR, auth);
    }


    private YunjiWsPool createPool(WsUrlSuffixEnum suffix, AuthResult.AuthDataBean auth) {
        return new YunjiWsPool(property.getKeepAliveTime(),
                property.getCorePoolSize(),
                property.getMaximumPoolSize(),
                property.getWsUrl() + suffix.getPath(),
                auth,
                this::update);
    }

    public void atsStart(@NotNull AtsStart dto, String deviceTag, String deviceTag2) {
        seqCacheDevice.put(dto.getSeq(), deviceTag);
        JSONObject languageObj = new JSONObject();
        languageObj.put("from", dto.getFrom());
        languageObj.put("to", dto.getTo());
        languageCache.put(dto.getSeq(), languageObj);
        if (StringUtils.isNotBlank(deviceTag2)) seqCacheDevice2.put(dto.getSeq(), deviceTag2);
        yunjiAtsPool.atsStart(dto);
    }

    public void atsDoing(@NotNull AtsDoing dto) {
        seqCacheDevice.getIfPresent(dto.getSeq());
        seqCacheDevice2.getIfPresent(dto.getSeq());
        yunjiAtsPool.atsDoing(dto);
    }

    public void atsEnd(@NotNull AtsEnd dto) {
        seqCacheDevice.getIfPresent(dto.getSeq());
        seqCacheDevice2.getIfPresent(dto.getSeq());
        yunjiAtsPool.atsEnd(dto);
    }

    public void atStart(@NotNull AtStart dto, String deviceTag, String deviceTag2) {
        seqCacheDevice.put(dto.getSeq(), deviceTag);
        if (StringUtils.isNotBlank(deviceTag2)) seqCacheDevice2.put(dto.getSeq(), deviceTag2);
        yunjiJuHePool.atStart(dto);
    }

    public void asrStart(@NotNull AsrStart dto, String deviceTag, String deviceTag2) {
        seqCacheDevice.put(dto.getSeq(), deviceTag);
        if (StringUtils.isNotBlank(deviceTag2)) seqCacheDevice2.put(dto.getSeq(), deviceTag2);
        yunjiJuHePool.asrStart(dto);
    }

    public void asrDoing(@NotNull AsrDoing dto) {
        seqCacheDevice.getIfPresent(dto.getSeq());
        seqCacheDevice2.getIfPresent(dto.getSeq());
        yunjiJuHePool.asrDoing(dto);
    }

    public void asrEnd(@NotNull AsrEnd dto) {
        seqCacheDevice.getIfPresent(dto.getSeq());
        seqCacheDevice2.getIfPresent(dto.getSeq());
        yunjiJuHePool.asrEnd(dto);
    }

    public void tt(@NotNull TtDTO dto, String deviceTag, String deviceTag2) {
        seqCacheDevice.put(dto.getSeq(), deviceTag);
        if (StringUtils.isNotBlank(deviceTag2)) seqCacheDevice2.put(dto.getSeq(), deviceTag2);
        yunjiJuHePool.tt(dto);
    }

    public void ts(@NotNull TsDTO dto, String deviceTag, String deviceTag2) {
        seqCacheDevice.put(dto.getSeq(), deviceTag);
        JSONObject languageObj = new JSONObject();
        languageObj.put("from", dto.getFrom());
        languageObj.put("to", dto.getTo());
        languageCache.put(dto.getSeq(),languageObj);
        if (StringUtils.isNotBlank(deviceTag2)) seqCacheDevice2.put(dto.getSeq(), deviceTag2);
        log.info("发起TS翻译, dto：{}, deviceTag：{}, deviceTag2：{}", dto, deviceTag, deviceTag2);
        yunjiJuHePool.ts(dto);
    }

    public void tts(@NotNull TtsDTO dto, String deviceTag, String deviceTag2) {
        seqCacheDevice.put(dto.getSeq(), deviceTag);
        if (StringUtils.isNotBlank(deviceTag2)) seqCacheDevice2.put(dto.getSeq(), deviceTag2);
        yunjiJuHePool.tts(dto);
    }

    public void rAsrStart(@NotNull RasrStartDTO dto, String deviceTag, String deviceTag2) {
        seqCacheDevice.put(dto.getSeq(), deviceTag);
        if (StringUtils.isNotBlank(deviceTag2)) seqCacheDevice2.put(dto.getSeq(), deviceTag2);
        yunjiRasrPool.rAsrStart(dto);
    }

    public void rAsrDoing(String seq, byte[] bytes) {
        seqCacheDevice.getIfPresent(seq);
        seqCacheDevice2.getIfPresent(seq);
        yunjiRasrPool.rAsrDoing(seq, bytes);
    }

    public void rAsrEnd(@NotNull RasrEndDTO dto) {
        seqCacheDevice.getIfPresent(dto.getSeq());
        seqCacheDevice2.getIfPresent(dto.getSeq());
        yunjiRasrPool.rAsrEnd(dto);
    }

    public void atBinaryStart(@NotNull AtStart dto, String deviceTag, String deviceTag2) {
        seqCacheDevice.put(dto.getSeq(), deviceTag);
        if (StringUtils.isNotBlank(deviceTag2)) seqCacheDevice2.put(dto.getSeq(), deviceTag2);
        yunjiJuHePool.binaryStart(dto.getSeq(), dto.toJsonString());
    }

    public void asrBinaryStart(@NotNull AsrStart dto, String deviceTag, String deviceTag2) {
        seqCacheDevice.put(dto.getSeq(), deviceTag);
        if (StringUtils.isNotBlank(deviceTag2)) seqCacheDevice2.put(dto.getSeq(), deviceTag2);
        yunjiJuHePool.binaryStart(dto.getSeq(), dto.toJsonString());
    }

    public void atsBinaryStart(@NotNull AtsStart dto, String deviceTag, String deviceTag2) {
        seqCacheDevice.put(dto.getSeq(), deviceTag);
        if (StringUtils.isNotBlank(deviceTag2)) seqCacheDevice2.put(dto.getSeq(), deviceTag2);
        yunjiAtsPool.binaryStart(dto.getSeq(), dto.toJsonString());
    }

    public void asrBinaryDoing(String seq, byte[] bytes) {
        seqCacheDevice.getIfPresent(seq);
        seqCacheDevice2.getIfPresent(seq);
        yunjiJuHePool.binaryDoing(seq, bytes);
    }

    public void atsBinaryDoing(String seq, byte[] bytes) {
        seqCacheDevice.getIfPresent(seq);
        seqCacheDevice2.getIfPresent(seq);
        yunjiAtsPool.binaryDoing(seq, bytes);
    }

    public JSONObject getAtsLanguage(String seq) {
        return languageCache.getIfPresent(seq);
    }

    @Override
    public void onRemoval(RemovalNotification<String, String> notification) {

    }

    public static void main(String[] args) {
        AuthResult.AuthDataBean auth = AuthUtil.auth("http://rtrans.yunjivip.cn/api/auth", "11a5734f74aeaeb0c9", "9f0c146dc972ac6863139a7baf80929d");
        String authentication = auth.getAuthentication();
        System.out.println(authentication);
    }
}
