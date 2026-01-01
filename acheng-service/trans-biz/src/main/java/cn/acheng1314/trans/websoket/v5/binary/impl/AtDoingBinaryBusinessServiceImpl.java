package cn.acheng1314.trans.websoket.v5.binary.impl;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.components.YunjiPoolComponent;
import cn.acheng1314.trans.dto.ws.v5.ATControlDTO;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.websoket.v5.binary.IDoingBinaryBusinessService;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheComponentV5;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheModelV5;
import cn.acheng1314.trans.websoket.v5.service.IMessageV5Service;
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
public class AtDoingBinaryBusinessServiceImpl implements IDoingBinaryBusinessService {

    @Autowired
    private YunjiPoolComponent component;

    @Autowired
    private RequestCacheComponentV5 requestCacheComponentV5;

    @Override
    public void start(Session session, String message, String deviceTag) {
        ATControlDTO dto = JSONObject.parseObject(message, ATControlDTO.class);
        if (StringUtils.isBlank(dto.getSeq())) {
            dto.setCode(HttpStatus.BAD_REQUEST.value());
            dto.setMsg("seq不能为空！");
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (StringUtils.isBlank(dto.getFlag())) {
            dto.setCode(HttpStatus.BAD_REQUEST.value());
            dto.setMsg("flag不能为空！");
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (StringUtils.isBlank(dto.getAsrFormat())) {
            dto.setCode(HttpStatus.BAD_REQUEST.value());
            dto.setMsg("asrFormat不能为空！");
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (null == dto.getFrom() || 0 == dto.getFrom()) {
            dto.setCode(HttpStatus.BAD_REQUEST.value());
            dto.setMsg("from不能为空！");
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (null == dto.getTo() || 0 == dto.getTo()) {
            dto.setCode(HttpStatus.BAD_REQUEST.value());
            dto.setMsg("to不能为空！");
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        log.info("[AT] -> [START] -> seq:{}, 设备号:{}, 请求参数: {}", dto.getSeq(), deviceTag, JSON.toJSONString(dto));
        component.atBinaryStart(new AtStart(IMessageV5Service.startFlag, dto.getFrom(), dto.getTo(), dto.getAsrFormat(), dto.getSeq(), ActionEnum.at.getAction().toUpperCase())
                , deviceTag
                , dto.getReceiver()
        );
        requestCacheComponentV5.putModel(dto.getSeq(), RequestCacheModelV5.builder(session, dto, System.currentTimeMillis()));
    }

    @Override
    public void doing(String seq, byte[] bytes) {
        requestCacheComponentV5.refresh(seq);
        component.asrBinaryDoing(seq, bytes);
    }

    @Override
    public void end(String seq) {
        log.info("[AT] -> [END] -> seq:{}", seq);
        requestCacheComponentV5.refresh(seq);
        component.asrEnd(new AsrEnd(IMessageV5Service.endFlag, seq, ActionEnum.at.getAction()));
    }
}
