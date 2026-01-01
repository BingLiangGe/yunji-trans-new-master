package com.yunji.ws.service.impl;

import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.Byte2StringUtil;
import cn.acheng1314.trans.dto.TtsReqDTO;
import cn.acheng1314.trans.feign.RemoteTransApi;
import com.alibaba.fastjson.JSONObject;
import com.yunji.ws.dto.ControlDTO;
import com.yunji.ws.dto.StringMsgDTO;
import com.yunji.ws.pojo.Session;
import com.yunji.ws.service.IMessageService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * tts处理器
 */
@Service
@AllArgsConstructor
@Slf4j
public class TtsMessageServiceImpl implements IMessageService {

    private final RemoteTransApi remoteTransApi;

    @Override
    public void processMessage(Session session, ControlDTO dto) {
        //获取消息内容
        StringMsgDTO msgDTO = JSONObject.parseObject(JSONObject.toJSONString(dto.getData()), StringMsgDTO.class);

        //调用微服务实现tts
        TtsReqDTO ttsReqDTO = new TtsReqDTO();
        ttsReqDTO.setLangId(msgDTO.getFromId());
        ttsReqDTO.setLang(msgDTO.getToId().toString());
        ttsReqDTO.setDeviceId(dto.getSeq().split("_")[1]);
        ttsReqDTO.setIp("127.0.0.1");
        ttsReqDTO.setText(msgDTO.getData());
        ResponseWrap<List<byte[]>> ttsResult = remoteTransApi.ttsEncode(ttsReqDTO);
        if (HttpStatus.OK.value() == ttsResult.getCode()) {
            //tts返回数据<PCM Audio data in raw bytes>
            log.info(session.id() + "- tts response -> start");
            //tts返回数据进行标识，开始start，数据data，结束end

            dto.setFlag(startFlag);
            dto.setMethod(method);
            msgDTO.setData(null);
            dto.setData(msgDTO);
            session.sendText(JSONObject.toJSONString(dto));

            for (byte[] temp : ttsResult.getData()) {
                dto.setFlag(doingFlag);
                msgDTO.setData(Byte2StringUtil.byteArrayToHexString(temp));
                dto.setData(msgDTO);
                session.sendText(JSONObject.toJSONString(dto));
            }

            dto.setFlag(endFlag);
            msgDTO.setData(null);
            dto.setData(msgDTO);
            session.sendText(JSONObject.toJSONString(dto));

            log.info(session.id() + "-> ttsEncode -> end");
        }

    }
}
