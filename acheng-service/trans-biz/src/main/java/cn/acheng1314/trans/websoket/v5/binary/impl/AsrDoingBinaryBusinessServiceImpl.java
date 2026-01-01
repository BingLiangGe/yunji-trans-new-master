package cn.acheng1314.trans.websoket.v5.binary.impl;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.components.YunjiPoolComponent;
import cn.acheng1314.trans.dto.ws.v5.ASRControlDTO;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.websoket.v5.binary.IDoingBinaryBusinessService;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheComponentV5;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheModelV5;
import cn.acheng1314.trans.websoket.v5.service.IMessageV5Service;
import cn.acheng1314.yunji.bean.AsrEnd;
import cn.acheng1314.yunji.bean.AsrStart;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AsrDoingBinaryBusinessServiceImpl implements IDoingBinaryBusinessService {

    @Autowired
    private RequestCacheComponentV5 cacheComponent;

    @Autowired
    private YunjiPoolComponent component;

    @Override
    public void start(Session session, String message, String deviceTag) {
        ASRControlDTO dto = JSON.parseObject(message, ASRControlDTO.class);
        log.info("【「ASR」<->「START」】-> 访问用户：{}, deviceTag:{}, 请求参数：{}", dto.getSeq(), deviceTag, JSON.toJSONString(dto));
        cacheComponent.putModel(dto.getSeq(), RequestCacheModelV5.builder(session, dto, System.currentTimeMillis()));
        component.asrBinaryStart(new AsrStart(IMessageV5Service.startFlag, dto.getFrom(), dto.getFormat(), dto.getSeq(), ActionEnum.asr.getAction().toUpperCase()), deviceTag, dto.getReceiver());
    }

    @Override
    public void doing(String seq, byte[] bytes) {
        if (bytes.length == 0) return;
        cacheComponent.refresh(seq);
        component.asrBinaryDoing(seq, bytes);
    }

    @Override
    public void end(String seq) {
        log.info("【「ASR」<->「END」】-> 访问用户：{}", seq);
        cacheComponent.refresh(seq);
        component.asrEnd(new AsrEnd(IMessageV5Service.endFlag, seq, ActionEnum.asr.getAction().toUpperCase()));
    }
}
