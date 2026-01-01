package com.yunji.ws.service.impl;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.AsrListReqDTO;
import cn.acheng1314.trans.dto.TtReqDTO;
import cn.acheng1314.trans.feign.RemoteTransApi;
import com.alibaba.fastjson.JSONObject;
import com.yunji.ws.dto.ControlDTO;
import com.yunji.ws.dto.StringMsgDTO;
import com.yunji.ws.enums.ActionEnum;
import com.yunji.ws.enums.AsrOrTtsProcessEnum;
import com.yunji.ws.pojo.Session;
import com.yunji.ws.service.IMessageService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * asr处理器
 */
@Service
@Slf4j
@AllArgsConstructor
public class AsrMessageServiceImpl implements IMessageService {

    private final RemoteTransApi remoteTransApi;

    /**
     * asr的核心缓存，防止多消息并发冲突
     */
    private Map<String, List<String>> data;

    @PostConstruct
    private void init() {
        data = new ConcurrentHashMap<>();
    }

    @Override
    public void processMessage(Session session, ControlDTO dto) {
        String sessionId = session.id().asLongText();
        switch (Objects.requireNonNull(AsrOrTtsProcessEnum.getByFlag(dto.getFlag()))) {
            case start: {
                initList(sessionId);
            }
            break;
            case end: {
                processData(session, dto);
                destroyList(sessionId);
            }
            break;
            case doing: {
                saveList(sessionId, dto.getData());
            }
            break;

            default:
                throw new IllegalStateException("不可预知的处理: " + dto.getFlag());
        }

    }

    /**
     * 清理缓存数据
     *
     * @param sessionId
     */
    private void destroyList(String sessionId) {
        data.remove(sessionId);
    }

    private void processData(Session session, ControlDTO dto) {
        List<String> list = data.get(session.id().asLongText());

        StringMsgDTO msgDTO = JSONObject.parseObject(JSONObject.toJSONString(dto.getData()), StringMsgDTO.class);

        AsrListReqDTO asrReqDto = new AsrListReqDTO();
        asrReqDto.setLangId(msgDTO.getFromId());
        asrReqDto.setLang(msgDTO.getToId().toString());
        asrReqDto.setIp("127.0.0.1");
        asrReqDto.setDeviceId(dto.getSeq().split("_")[1]);
        asrReqDto.setData(list);

        log.info("翻译服务 -> asr访问数据：{}", JSONObject.toJSONString(asrReqDto));
        ResponseWrap<String> asrResult = remoteTransApi.asrDecode(asrReqDto);

        if (HttpStatus.OK.value() == asrResult.getCode()) {
            //检测fromId和toId不相同 需要执行一次tt翻译
//            if (!msgDTO.getFromId().equals(msgDTO.getToId())) {
//                TtReqDTO ttReqDTO = new TtReqDTO();
//                ttReqDTO.setFromId(msgDTO.getFromId());
//                ttReqDTO.setToId(msgDTO.getToId());
//                ttReqDTO.setDeviceId(dto.getSeq().split("_")[1]);
//                ttReqDTO.setIp("127.0.0.1");
//
//                //将asr识别的文字放入tt请求实现文字翻译
//                ttReqDTO.setText(asrResult.getData());
//
//                ResponseWrap<String> responseWrap = remoteTransApi.translate(ttReqDTO);
//
//                msgDTO.setData(responseWrap.getData());
//                dto.setAction(ActionEnum.tt.getAction());
//            } else {
//                msgDTO.setData(asrResult.getData());
//            }
            msgDTO.setData(asrResult.getData());
            dto.setMethod(method);
            dto.setData(msgDTO);
            session.sendText(JSONObject.toJSONString(dto));
        }
    }

    private void saveList(String sessionId, Serializable msg) {
        List<String> list = data.get(sessionId);
        list.add(JSONObject.parseObject(JSONObject.toJSONString(msg), StringMsgDTO.class).getData());
        data.put(sessionId, list);
    }

    private void initList(String sessionId) {
        List<String> list = data.computeIfAbsent(sessionId, k -> new ArrayList<>());
    }
}
