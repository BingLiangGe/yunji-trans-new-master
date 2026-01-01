package cn.acheng1314.trans.websoket.v5.service.impl;

import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.components.YunjiPoolComponent;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.v5.TSControlDTO;
import cn.acheng1314.trans.enums.ResponseStatusEnum;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheComponentV5;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheModelV5;
import cn.acheng1314.trans.websoket.v5.service.IMessageV5Service;
import cn.acheng1314.yunji.bean.TsDTO;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * @Title: ATS服务路由
 * @Author: X-TAN
 * @Date: 2020/5/14 11:33
 */
@Slf4j
@Service
public class TSMessageV5ServiceImpl implements IMessageV5Service {

    @Autowired
    private YunjiPoolComponent component;

    @Autowired
    private RequestCacheComponentV5 cacheComponent;

    @Override
    public void processMessage(Session session, String message, WsMessageBindDTO bindDTO) {
        TSControlDTO dto = JSON.parseObject(message, TSControlDTO.class);
        log.info("[TS] -> 请求参数 -> {}", JSON.toJSONString(dto));
        if (null == dto.getFrom() || 0 == dto.getFrom()) {
            dto.fail(ResponseStatusEnum.SOURCE_LANG_NOT_FOUND);
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (StringUtils.isBlank(dto.getSeq())) {
            dto.fail(ResponseStatusEnum.SEQ_NOT_BLANK);
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (StringUtils.isBlank(dto.getAudioFormat())) {
            dto.fail(ResponseStatusEnum.AUDIO_FORMAT_FAIL);
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (null == dto.getTo() || 0 == dto.getTo()) {
            dto.fail(ResponseStatusEnum.TARGET_LANG_NOT_FOUND);
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (StringUtils.isBlank(dto.getData())) {
//            dto.setCode(HttpStatus.BAD_REQUEST.value());
//            dto.setMsg("data不能为空");
//            session.sendText(JSON.toJSONString(dto));
            return;
        }
        cacheComponent.putModel(dto.getSeq(), RequestCacheModelV5.builder(session, dto, System.currentTimeMillis()));
        component.ts(new TsDTO(
                        dto.getSeq(),
                        dto.getData(),
                        dto.getFrom(),
                        dto.getTo(),
                        dto.getAudioFormat(),
                        dto.getReturnDataType(),
                        dto.getAction()),
                bindDTO.getDeviceTag(),
                dto.getReceiver()
        );
    }
}
