package cn.acheng1314.trans.websoket.v5.service.impl;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.util.Byte2StringUtil;
import acheng1314.cn.util.StringUtils;
import cn.acheng1314.natives.components.OpusComponent;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.components.YunjiPoolComponent;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.v5.RASRControlDTO;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.enums.AsrOrTtsProcessEnum;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheComponentV5;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheModelV5;
import cn.acheng1314.trans.websoket.v5.service.IMessageV5Service;
import cn.acheng1314.yunji.bean.RasrEndDTO;
import cn.acheng1314.yunji.bean.RasrStartDTO;
import com.alibaba.fastjson.JSON;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class RASRMessageV5ServiceImpl implements IMessageV5Service {

    @Autowired
    private RequestCacheComponentV5 cacheComponent;

    @Autowired
    private YunjiPoolComponent component;

    private final LoadingCache<String, String> formatCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(15, TimeUnit.SECONDS)
            .build(new CacheLoader<String, String>() {
                @Override
                public String load(String key) {
                    return null;
                }
            });

    private final LoadingCache<String, String> sessionIdCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(15, TimeUnit.SECONDS)
            .build(new CacheLoader<String, String>() {
                @Override
                public String load(String key) {
                    return null;
                }
            });

    @Override
    public void processMessage(Session session, String message, WsMessageBindDTO bindDTO) {
        RASRControlDTO dto = JSON.parseObject(message, RASRControlDTO.class);
        switch (Objects.requireNonNull(AsrOrTtsProcessEnum.getByFlag(dto.getFlag()))) {
            case start: {
                log.info("【「RASR」<->「START」】请求参数 ->"
                                + "【「RASR」<->「START」】访问用户：{},"
                                + "【「RASR」<->「START」】请求参数：{}"
                                + "【「RASR」<->「START」】请求参数[bindDTO]：{}",
                        dto.getSeq(), JSON.toJSONString(dto), JSON.toJSONString(bindDTO));
                cacheComponent.putModel(dto.getSeq(), RequestCacheModelV5.builder(session, dto, System.currentTimeMillis()));
                sessionIdCache.put(session.id().asLongText(), dto.getSeq());
                formatCache.put(dto.getSeq(), dto.getFormat());

                //TODO 只支持 pcm wav
                component.rAsrStart(new RasrStartDTO(dto.getSeq(), dto.getFrom(), dto.getTo(), ActionEnum.rasr.name(), AudioFormatEnum.PCM.getValue(), startFlag, dto.getSeq())
                        , bindDTO.getDeviceTag()
                        , dto.getReceiver()
                );
                break;
            }
            case doing: {
//                RASRControlDTO  = sessionIdCache.getIfPresent(session.id().asLongText());
                //如果客户端断线后重连，会导致session连接失效，重新塞入session
                if (!cacheComponent.isActivity(dto.getSeq())) {
                    cacheComponent.updateModel(dto.getSeq(), RequestCacheModelV5.builder(session, dto, System.currentTimeMillis()));
                }
                if (StringUtils.isEmpty(dto.getData())) return;
                cacheComponent.refresh(dto.getSeq());
                component.rAsrDoing(dto.getSeq(), convert(formatCache.getIfPresent(dto.getSeq()), dto.getData()));
                break;
            }
            case end: {
                log.info("【「RASR」<->「END」】请求参数 ->"
                                + "【「RASR」<->「END」】访问用户：{},"
                                + "【「RASR」<->「END」】请求参数：{}"
                                + "【「RASR」<->「END」】请求参数[bindDTO]：{}",
                        dto.getSeq(), JSON.toJSONString(dto), JSON.toJSONString(bindDTO));
                cacheComponent.refresh(dto.getSeq());
                component.rAsrEnd(new RasrEndDTO(dto.getSeq(), ActionEnum.rasr.name(), endFlag));
                formatCache.invalidate(dto.getSeq());
                break;
            }
            default: {
                throw new IllegalStateException("不可预知的处理: " + dto.getFlag());
            }
        }
    }

    public void doing(Session session, String deviceTag, byte[] bytes) {
        String seq = sessionIdCache.getIfPresent(session.id().asLongText());
        if (StringUtils.isEmpty(seq)) {
            log.info("【「RASR」<->「DOING」】, 请求方式:byte[], deviceTag:{}, seq获取为空", deviceTag);
            return;
        }
        RequestCacheModelV5 cacheIfPresent = cacheComponent.getCacheIfPresent(seq);
        if (cacheIfPresent != null && !cacheIfPresent.getSession().isActive()) {
            cacheComponent.updateModel(seq, RequestCacheModelV5.builder(session, cacheIfPresent.getModel(), cacheIfPresent.getStartTime()));
        }
        if (bytes.length <= 0) return;
        if (!StringUtils.isEmpty(seq)) {
            cacheComponent.refresh(seq);
        }
        sessionIdCache.refresh(session.id().asLongText());
        component.rAsrDoing(seq, bytes);
    }

    private byte[] convert(String format, String data) {
        if (AudioFormatEnum.OPUS.getValue().equals(format)) {
            return OpusComponent.decode(Byte2StringUtil.hexStringToByteArray(data));
        }
        return Byte2StringUtil.hexStringToByteArray(data);
    }
}
