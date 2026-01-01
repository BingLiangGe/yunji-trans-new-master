package cn.acheng1314.trans.websoket.v1.impl.translate;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.components.SessionComponent;
import cn.acheng1314.trans.dto.ControlDTO;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.entity.TransQuick;
import cn.acheng1314.trans.entity.TransQuickTarget;
import cn.acheng1314.trans.service.ITransQuickService;
import cn.acheng1314.trans.service.ITransQuickTargetService;
import cn.acheng1314.trans.websoket.v1.IMessageV1Service;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.stream.Collectors;

/**
 * @author snh
 * @description: TODO 快捷用语处理
 * @date 2022/4/15
 */
@Slf4j
@Service
public class QuickMessageV1ServiceImpl implements IMessageV1Service {

    @Autowired
    private ITransQuickService transQuickService;

    @Autowired
    private ITransQuickTargetService transQuickTargetService;

    @Autowired
    private SessionComponent sessionComponent;


    @Override
    public void processMessage(Session session, ControlDTO dto, WsMessageBindDTO bindDTO) {
        log.info("[Quick] -> 参数：{}", dto);
        if (null == dto.getData().getFromId() || 0 == dto.getData().getFromId()) {
            dto.setCode(HttpStatus.BAD_REQUEST.value());
            dto.setMsg("fromId不能为空！");
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (StringUtils.isBlank(dto.getSeq())) {
            dto.setCode(HttpStatus.BAD_REQUEST.value());
            dto.setMsg("seq不能为空！");
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (null == dto.getData().getToId() || 0 == dto.getData().getToId()) {
            dto.setCode(HttpStatus.BAD_REQUEST.value());
            dto.setMsg("toId不能为空！");
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (StringUtils.isBlank(dto.getData().getQuickData())) {
            dto.setCode(HttpStatus.BAD_REQUEST.value());
            dto.setMsg("quickData不能为空");
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        String quickData = dto.getData().getQuickData();
        TransQuick quick = transQuickService.getQuickById(quickData);
        if (quick == null) {
            dto.setCode(HttpStatus.NOT_FOUND.value());
            dto.setMsg(String.format("quick code %s not found", quickData));
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        //发送方
        String device1 = bindDTO.getDeviceTag();
        //接收方
        String device2 = dto.getReceiver();
        TransQuickTarget quickTarget = transQuickTargetService.getQuickTargetByQuickCodeAndLang(quick.getQuickCode(), dto.getData().getToId().intValue());
        if (quickTarget == null) {
            dto.setCode(HttpStatus.BAD_REQUEST.value());
            dto.setMsg(String.format("quick not support %s language id", dto.getData().getToId()));
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        JSONObject ttMessage = assemblyTT(quickTarget.getTargetLanguage(), device1, dto);
        JSONObject ttsMessage = assemblyTTS(quickTarget.getTargetTts(), device1, dto);
        if (StringUtils.isNotBlank(device1)) {
            Collection<Session> sessionList = sessionComponent.getSessionList(device1);
            if (sessionList == null || sessionList.size() == 0) {
                log.info("quick -> 无法找到对应master的推送管道！");
                return;
            }
            log.info("quick -> 找到对应的master推送管道：{}", sessionList.stream().map(session1 -> session1.id().asShortText()).collect(Collectors.toList()));
            Session screenSession = sessionComponent.getScreenSession(device1);
            if (screenSession != null
                    && device1.equals(screenSession.getAttribute("master"))) {
                log.info("quick -> master投屏推送：{}", screenSession.id().asLongText());
                ttMessage.put("clientType", "master");
                ttMessage.put("source", quick.getQuickLanguage());
                screenSession.sendText(ttMessage.toJSONString());
            }
            sessionList.parallelStream().forEach(session1 -> {
                session1.sendText(ttMessage.toJSONString());
                session1.sendText(ttsMessage.toJSONString());
            });
        }

        if (StringUtils.isNotBlank(device2)) {
            Collection<Session> sessionList = sessionComponent.getSessionList(device2);
            if (sessionList == null || sessionList.size() == 0) {
                log.info("quick -> 无法找到对应slave的推送管道！");
                return;
            }
            log.info("quick -> 找到对应的slave推送管道：{}", sessionList.stream().map(session1 -> session1.id().asShortText()).collect(Collectors.toList()));
            Session screenSession = sessionComponent.getScreenSession(device2);
            if (screenSession != null
                    && device2.equals(screenSession.getAttribute("master"))) {
                log.info("quick -> slave投屏推送：{}", screenSession.id().asLongText());
                ttMessage.put("clientType", "slave");
                ttMessage.put("source", quick.getQuickLanguage());
                screenSession.sendText(ttMessage.toJSONString());
            }
            sessionList.parallelStream().forEach(session1 -> {
                session1.sendText(ttMessage.toJSONString());
                session1.sendText(ttsMessage.toJSONString());
            });
        }

    }


    /**
     * 装配TT结果
     */
    public JSONObject assemblyTT(String data, String receiver, ControlDTO dto) {
        JSONObject message = new JSONObject();
        message.put("action", dto.getAction());
        message.put("code", HttpStatus.OK.value());
        message.put("msg", "成功");
        message.put("data", data);
        message.put("step", "TT");
        message.put("from", dto.getData().getFromId());
        message.put("to", dto.getData().getToId());
        message.put("receiver", receiver);
        message.put("seq", dto.getSeq());
        return message;
    }

    /**
     * 装配TTS结果
     */
    public JSONObject assemblyTTS(String data, String receiver, ControlDTO dto) {
        JSONObject message = new JSONObject();
        message.put("action", dto.getAction());
        message.put("code", HttpStatus.OK.value());
        message.put("msg", "成功");
        message.put("data", data);
        message.put("receiver", receiver);
        message.put("step", "TTS");
        message.put("from", dto.getData().getFromId());
        message.put("to", dto.getData().getToId());
        message.put("returnDataType", "url");
        message.put("seq", dto.getSeq());
        return message;
    }


}

