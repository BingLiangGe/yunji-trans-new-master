package cn.acheng1314.trans.websoket.v5.service.impl;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.components.YunjiPoolComponent;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.v5.ATSControlDTO;
import cn.acheng1314.trans.enums.AsrOrTtsProcessEnum;
import cn.acheng1314.trans.enums.ResponseStatusEnum;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheComponentV5;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheModelV5;
import cn.acheng1314.trans.websoket.v5.service.IMessageV5Service;
import cn.acheng1314.yunji.bean.*;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @Title: ATS组装服务
 * @Author: X-TAN
 * @Date: 2020/5/14 11:33
 */
@Slf4j
@Service
public class ATSMessageV5ServiceImpl implements IMessageV5Service {

    @Autowired
    private RequestCacheComponentV5 cacheComponent;

    @Autowired
    private YunjiPoolComponent component;

    /**
     * 支持ATS逐步处理
     *
     * @param session
     * @param message
     * @param bindDTO
     */
    public void processMessage(Session session, String message, WsMessageBindDTO bindDTO) {
        ATSControlDTO dto = JSON.parseObject(message, ATSControlDTO.class);
        if (StringUtils.isBlank(dto.getSeq())) {
            dto.fail(ResponseStatusEnum.SEQ_NOT_BLANK);
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (StringUtils.isBlank(dto.getFlag())) {
            dto.fail(ResponseStatusEnum.FLAG_NOT_BLANK);
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        switch (Objects.requireNonNull(AsrOrTtsProcessEnum.getByFlag(dto.getFlag()))) {
            case start: {
                if (null == dto.getFrom() || 0 == dto.getFrom()) {
                    dto.fail(ResponseStatusEnum.SOURCE_LANG_NOT_FOUND);
                    session.sendText(JSON.toJSONString(dto));
                    return;
                }
                if (null == dto.getTo() || 0 == dto.getTo()) {
                    dto.fail(ResponseStatusEnum.TARGET_LANG_NOT_FOUND);
                    session.sendText(JSON.toJSONString(dto));
                    return;
                }
                log.info("【「ATS」<->「START」】请求参数 ->"
                                + "【「ATS」<->「START」】访问用户：{},"
                                + "【「ATS」<->「START」】预选服务源为：{},"
                                + "【「ATS」<->「START」】请求参数「baseModel」：{}"
                                + "【「ATS」<->「START」】请求参数「WsMessageBindDTO」：{}",
                        dto.getSeq(), "yunji", JSON.toJSONString(dto), JSON.toJSONString(bindDTO));
                cacheComponent.putModel(dto.getSeq(), RequestCacheModelV5.builder(session, dto, System.currentTimeMillis()));
                component.atsStart(new AtsStart(dto.getFrom(), dto.getTo(), IMessageV5Service.startFlag, dto.getAsrFormat(), dto.getTtsFormat(), dto.getSeq(), dto.getReturnDataType())
                        , bindDTO.getDeviceTag()
                        , dto.getReceiver()
                );
                break;
            }
            case doing: {
                if (acheng1314.cn.util.StringUtils.isEmpty(dto.getData())) return;
                cacheComponent.refresh(dto.getSeq());
                component.atsDoing(new AtsDoing(IMessageV5Service.doingFlag, dto.getSeq(), dto.getData()));
                break;
            }
            case end: {
                log.info("【「ATS」<->「END」】请求参数 ->"
                                + "【「ATS」<->「END」】访问用户：{},"
                                + "【「ATS」<->「END」】预选服务源为：{},"
                                + "【「ATS」<->「END」】请求参数「baseModel」：{},"
                                + "【「ATS」<->「END」】请求参数「WsMessageBindDTO」：{}",
                        dto.getSeq(), "yunji", JSON.toJSONString(dto), JSON.toJSONString(bindDTO));
                cacheComponent.refresh(dto.getSeq());
                component.atsEnd(new AtsEnd(IMessageV5Service.endFlag, dto.getSeq()));
                break;
            }
            default: {
                throw new IllegalStateException("不可预知的处理: " + dto.getFlag());
            }
        }
    }
}
