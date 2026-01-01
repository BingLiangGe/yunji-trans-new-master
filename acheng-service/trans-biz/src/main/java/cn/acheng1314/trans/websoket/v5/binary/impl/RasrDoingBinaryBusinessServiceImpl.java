package cn.acheng1314.trans.websoket.v5.binary.impl;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.components.YunjiPoolComponent;
import cn.acheng1314.trans.dto.ws.v5.RASRControlDTO;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.websoket.v5.binary.IDoingBinaryBusinessService;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheComponentV5;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheModelV5;
import cn.acheng1314.trans.websoket.v5.service.IMessageV5Service;
import cn.acheng1314.yunji.bean.RasrEndDTO;
import cn.acheng1314.yunji.bean.RasrStartDTO;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RasrDoingBinaryBusinessServiceImpl implements IDoingBinaryBusinessService {

    @Autowired
    private RequestCacheComponentV5 cacheComponent;

    @Autowired
    private YunjiPoolComponent component;

    @Override
    public void start(Session session, String message, String deviceTag) {
        RASRControlDTO dto = JSON.parseObject(message, RASRControlDTO.class);
        log.info("[RASR] -> [START] -> seq:{}, 设备号:{}, 请求参数: {}", dto.getSeq(), deviceTag, JSON.toJSONString(dto));
        cacheComponent.putModel(dto.getSeq(), RequestCacheModelV5.builder(session, dto, System.currentTimeMillis()));
        //TODO 只支持 pcm wav
        component.rAsrStart(new RasrStartDTO(dto.getSeq(), dto.getFrom(), dto.getTo(), ActionEnum.rasr.name(), dto.getFormat(), IMessageV5Service.startFlag, dto.getSeq())
                , deviceTag
                , dto.getReceiver()
        );
    }

    @Override
    public void doing(String seq, byte[] bytes) {
        cacheComponent.refresh(seq);
        component.rAsrDoing(seq, bytes);
    }

    @Override
    public void end(String seq) {
        log.info("[RASR] -> [END] -> seq:{}", seq);
        cacheComponent.refresh(seq);
        component.rAsrEnd(new RasrEndDTO(seq, ActionEnum.rasr.name(), IMessageV5Service.endFlag));
    }
}
