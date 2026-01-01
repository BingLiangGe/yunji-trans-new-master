package cn.acheng1314.trans.websoket.v5.service.impl;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.components.YunjiPoolComponent;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.ATModel;
import cn.acheng1314.trans.dto.ws.v5.ATControlDTO;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.enums.ResponseStatusEnum;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheComponentV5;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheModelV5;
import cn.acheng1314.trans.websoket.v5.service.IMessageV5Service;
import cn.acheng1314.yunji.bean.AsrDoing;
import cn.acheng1314.yunji.bean.AsrEnd;
import cn.acheng1314.yunji.bean.AtStart;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * @Title: ASR服务
 * @Author: X-TAN
 * @Date: 2020/5/14 11:33
 */
@Slf4j
@Service
public class ATMessageV5ServiceImpl implements IMessageV5Service {

    @Autowired
    private YunjiPoolComponent component;

    @Autowired
    private RequestCacheComponentV5 requestCacheComponentV5;

    @Autowired
    private RequestCacheComponentV5 cacheComponent;

    @Override
    public void processMessage(Session session, String message, WsMessageBindDTO bindDTO) {
        ATControlDTO dto = JSONObject.parseObject(message, ATControlDTO.class);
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
        switch (dto.getFlag()) {
            case startFlag: {
                if (StringUtils.isBlank(dto.getAsrFormat())) {
                    dto.fail(ResponseStatusEnum.AUDIO_FORMAT_FAIL);
                    return;
                }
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
                log.info("[AT] -> START -> 请求参数 -> {}", JSON.toJSONString(dto));
                component.atStart(new AtStart(startFlag, dto.getFrom(), dto.getTo(), dto.getAsrFormat(), dto.getSeq(), ActionEnum.at.getAction().toUpperCase())
                        , bindDTO.getDeviceTag()
                        , dto.getReceiver()
                );
                requestCacheComponentV5.putModel(dto.getSeq(), RequestCacheModelV5.builder(session, dto, System.currentTimeMillis()));
                break;
            }
            case doingFlag: {
                if (StringUtils.isBlank(dto.getData())) {
//                    dto.setCode(HttpStatus.BAD_REQUEST.value());
//                    dto.setMsg("data不能为空！");
//                    session.sendText(JSON.toJSONString(dto));
                    return;
                }
                requestCacheComponentV5.refresh(dto.getSeq());
                component.asrDoing(new AsrDoing(doingFlag, dto.getSeq(), dto.getData(), ActionEnum.at.getAction()));
                break;
            }
            case endFlag: {
                log.info("[AT] -> END -> 请求参数 -> {}", JSON.toJSONString(dto));
                requestCacheComponentV5.refresh(dto.getSeq());
                component.asrEnd(new AsrEnd(endFlag, dto.getSeq(), ActionEnum.at.getAction()));
                break;
            }
            default:
                throw new IllegalStateException("不可预知的处理: " + dto.getFlag());
        }
    }
}
