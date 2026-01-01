package cn.acheng1314.trans.websoket.v5.service.impl.asr;

import acheng1314.cn.util.StringUtils;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.components.YunjiPoolComponent;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.v5.ASRControlDTO;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.enums.AsrOrTtsProcessEnum;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheComponentV5;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheModelV5;
import cn.acheng1314.trans.websoket.v5.service.IMessageV5Service;
import cn.acheng1314.yunji.bean.AsrDoing;
import cn.acheng1314.yunji.bean.AsrEnd;
import cn.acheng1314.yunji.bean.AsrStart;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @Title: ASR服务
 * @Author: X-TAN
 * @Date: 2020/5/14 11:33
 */
@Slf4j
@Service
public class PlainVoiceToTextMessageV5ServiceImpl {

    @Autowired
    private RequestCacheComponentV5 cacheComponent;

    @Autowired
    private YunjiPoolComponent component;

    public void processMessage(Session session, ASRControlDTO dto, WsMessageBindDTO bindDTO) {
        switch (Objects.requireNonNull(AsrOrTtsProcessEnum.getByFlag(dto.getFlag()))) {
            case start: {
                log.info("【「ASR」<->「START」】请求参数 ->"
                                + "【「ASR」<->「START」】访问用户：{},"
                                + "【「ASR」<->「START」】请求参数：{}"
                                + "【「ASR」<->「START」】请求参数[bindDTO]：{}",
                        dto.getSeq(), JSON.toJSONString(dto), JSON.toJSONString(bindDTO));
                cacheComponent.putModel(dto.getSeq(), RequestCacheModelV5.builder(session, dto, System.currentTimeMillis()));
                component.asrStart(new AsrStart(IMessageV5Service.startFlag, dto.getFrom(), dto.getFormat(), dto.getSeq(), ActionEnum.asr.getAction().toUpperCase())
                        , bindDTO.getDeviceTag()
                        , dto.getReceiver()
                );
                break;
            }
            case doing: {
                if (StringUtils.isEmpty(dto.getData())) return;
                cacheComponent.refresh(dto.getSeq());
                component.asrDoing(new AsrDoing(IMessageV5Service.doingFlag, dto.getSeq(), dto.getData(), ActionEnum.asr.getAction().toUpperCase()));
                break;
            }
            case end: {
                log.info("【「ASR」<->「END」】请求参数 ->"
                                + "【「ASR」<->「END」】访问用户：{},"
                                + "【「ASR」<->「END」】请求参数：{}"
                                + "【「ASR」<->「END」】请求参数[bindDTO]：{}",
                        dto.getSeq(), JSON.toJSONString(dto), JSON.toJSONString(bindDTO));
                cacheComponent.refresh(dto.getSeq());
                component.asrEnd(new AsrEnd(IMessageV5Service.endFlag, dto.getSeq(), ActionEnum.asr.getAction().toUpperCase()));
                break;
            }
            default: {
                throw new IllegalStateException("不可预知的处理: " + dto.getFlag());
            }
        }
    }
}
