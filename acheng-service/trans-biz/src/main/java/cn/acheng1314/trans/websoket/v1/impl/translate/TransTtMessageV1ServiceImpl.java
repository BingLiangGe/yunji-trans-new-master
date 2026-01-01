package cn.acheng1314.trans.websoket.v1.impl.translate;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.components.YunjiPoolComponent;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.dto.ws.TTModel;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.websoket.v1.IMessageV1Service;
import cn.acheng1314.yunji.bean.TtDTO;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * @Title: TT服务
 * @Author: X-TAN
 * @Date: 2020/5/14 11:33
 */
@Slf4j
@Service
@Deprecated
public class TransTtMessageV1ServiceImpl {


    @Autowired
    private YunjiPoolComponent component;

    public void processMessage(Session session, BaseModel baseModel, WsMessageBindDTO bindDTO) {
        TTModel dto = JSON.parseObject(JSON.toJSONString(baseModel.getData()), TTModel.class);
        log.info("[TT] -> 请求参数 -> {}", JSON.toJSONString(dto));
        if (null == dto.getFromId() || 0 == dto.getFromId()) {
            baseModel.setCode(HttpStatus.BAD_REQUEST.value());
            baseModel.setMsg("fromId不能为空！");
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (StringUtils.isBlank(baseModel.getSeq())) {
            baseModel.setCode(HttpStatus.BAD_REQUEST.value());
            baseModel.setMsg("seq不能为空！");
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (null == dto.getToId() || 0 == dto.getToId()) {
            baseModel.setCode(HttpStatus.BAD_REQUEST.value());
            baseModel.setMsg("toId不能为空！");
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (StringUtils.isBlank(dto.getData())) {
            baseModel.setCode(HttpStatus.BAD_REQUEST.value());
            baseModel.setMsg("data不能为空");
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        component.seqTransTtDtoCache.put(baseModel.getSeq(), JSON.toJSONString(baseModel));
        component.tt(new TtDTO(dto.getData(),
                        baseModel.getSeq(),
                        dto.getFromId(),
                        dto.getToId(),
                        ActionEnum.tt.getAction().toUpperCase()
                ),
                bindDTO.getDeviceTag(),
                baseModel.getReceiver()
        );
    }
}
