package cn.acheng1314.trans.websoket.v5.binary.impl;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.components.YunjiPoolComponent;
import cn.acheng1314.trans.dto.ws.v5.ATSControlDTO;
import cn.acheng1314.trans.websoket.v5.binary.IDoingBinaryBusinessService;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheComponentV5;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheModelV5;
import cn.acheng1314.trans.websoket.v5.service.IMessageV5Service;
import cn.acheng1314.yunji.bean.AtsEnd;
import cn.acheng1314.yunji.bean.AtsStart;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * @Title: ATS组装服务
 * @Author: X-TAN
 * @Date: 2020/5/14 11:33
 */
@Slf4j
@Service
public class AtsDoingBinaryBusinessServiceImpl implements IDoingBinaryBusinessService {

    @Autowired
    private RequestCacheComponentV5 cacheComponent;

    @Autowired
    private YunjiPoolComponent component;

    @Override
    public void start(Session session, String message, String deviceTag) {
        ATSControlDTO dto = JSON.parseObject(message, ATSControlDTO.class);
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
        log.info("[ATS] -> [START] -> seq:{}, 设备号:{}, 请求参数: {}", dto.getSeq(), deviceTag, JSON.toJSONString(dto));
        cacheComponent.putModel(dto.getSeq(), RequestCacheModelV5.builder(session, dto, System.currentTimeMillis()));
        component.atsBinaryStart(new AtsStart(dto.getFrom(), dto.getTo(), IMessageV5Service.startFlag, dto.getAsrFormat(), dto.getTtsFormat(), dto.getSeq(), dto.getReturnDataType())
                , deviceTag
                , dto.getReceiver()
        );
    }

    @Override
    public void doing(String seq, byte[] bytes) {
        if (bytes.length == 0) return;
        cacheComponent.refresh(seq);
        component.atsBinaryDoing(seq, bytes);
    }

    @Override
    public void end(String seq) {
        log.info("[ATS] -> [END] -> seq:{}", seq);
        cacheComponent.refresh(seq);
        component.atsEnd(new AtsEnd(IMessageV5Service.endFlag, seq));
    }
}
