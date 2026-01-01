package com.yunji.ws.service.impl;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TtReqDTO;
import cn.acheng1314.trans.feign.RemoteTransApi;
import com.alibaba.fastjson.JSONObject;
import com.yunji.ws.dto.ControlDTO;
import com.yunji.ws.dto.StringMsgDTO;
import com.yunji.ws.pojo.Session;
import com.yunji.ws.service.IMessageService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * tt处理器
 */
@Service
@AllArgsConstructor
@Qualifier(value = "textMessageService")
public class TextMessageServiceImpl implements IMessageService {

    private final RemoteTransApi remoteTransApi;

    @Override
    public void processMessage(Session session, ControlDTO dto) {

        StringMsgDTO msgDTO = JSONObject.parseObject(JSONObject.toJSONString(dto.getData()), StringMsgDTO.class);

        TtReqDTO ttReqDTO = new TtReqDTO();
        ttReqDTO.setFromId(msgDTO.getFromId());
        ttReqDTO.setToId(msgDTO.getToId());
        ttReqDTO.setText(msgDTO.getData());
        ttReqDTO.setDeviceId(dto.getSeq().split("_")[1]);
        ttReqDTO.setIp("127.0.0.1");
        ResponseWrap<String> responseWrap = remoteTransApi.translate(ttReqDTO);

        msgDTO.setData(responseWrap.getData());
        dto.setData(msgDTO);
        dto.setMethod(method);
        session.sendText(JSONObject.toJSONString(dto));
    }
}
