package cn.acheng1314.trans.websoket.v1;

import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.components.SessionComponent;
import cn.acheng1314.trans.components.YunjiPoolComponent;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ResponseSendV1 {

    @Autowired
    private SessionComponent sessionComponent;

    @Autowired
    private YunjiPoolComponent yunjiPoolComponent;


    public void response(String jsonStr, String seq, String device1, String device2) {
        log.info("seq:{}, master:{}, slave:{}", seq, device1, device2);
        //用于标识是切换语言的还是对话翻译的
        boolean changeLanguageFlag=false;

        if(StringUtils.isNotBlank(device1) && StringUtils.isNotBlank(device2)){
            changeLanguageFlag=true;
        }
        JSONObject json = JSON.parseObject(jsonStr);
        //后续ACK消息确认需发送方确认
        json.put("receiver",device1);
        if (StringUtils.isNotBlank(device1)) {
            Collection<Session> sessionList = sessionComponent.getSessionList(device1);
            if (null == sessionList || sessionList.size() == 0) {
                log.info("无法找到对应master的推送管道！");
                return;
            }
            log.info("找到对应的master推送管道：{}", sessionList.stream().map(session -> session.id().asShortText()).collect(Collectors.toList()));
            Session screenSession = sessionComponent.getScreenSession(device1);
            if (changeLanguageFlag
                    && screenSession != null
                    && device1.equals(screenSession.getAttribute("master"))) {
                log.info("master投屏推送：{}", screenSession.id().asLongText());
                send(screenSession, jsonStr, "master");
            }
            sessionList.parallelStream().forEach(session -> send(session, json.toJSONString(), ""));
        }
        if (StringUtils.isNotBlank(device2)) {
            Collection<Session> sessionList = sessionComponent.getSessionList(device2);
            if (null == sessionList || sessionList.size() == 0) {
                log.info("无法找到对应slave的推送管道！");
                return;
            }
            Session screenSession = sessionComponent.getScreenSession(device2);
            //推送投屏
            if (changeLanguageFlag
                    && screenSession != null
                    && device2.equals(screenSession.getAttribute("master"))) {
                log.info("slave投屏推送：{}", screenSession.id().asLongText());
                send(screenSession, jsonStr, "slave");
            }
            log.info("找到对应的slave推送管道：{}", sessionList.stream().map(session -> session.id().asShortText()).collect(Collectors.toList()));
            sessionList.parallelStream().forEach(session -> send(session, json.toJSONString(), ""));
        }

    }

    /**
     * 推送消息
     */
    private void send(Session session, String jsonStr, String clientType) {
        JSONObject response = JSON.parseObject(jsonStr);
        String action = response.getString("action");
        String step = response.getString("step");
        String data = response.getString("data");
        String seq = response.getString("seq");
        response.put("clientType", clientType);
        if ("TS".equalsIgnoreCase(action)) {
            String tsContent = sessionComponent.getTsContent(seq);
            response.put("source", tsContent);
        }
        //ATS 投屏需要知道语言
        if ("ATS".equalsIgnoreCase(action) || "TS".equalsIgnoreCase(action)) {
            JSONObject atsLanguage = yunjiPoolComponent.getAtsLanguage(seq);
            response.put("from", atsLanguage.get("from"));
            response.put("to", atsLanguage.get("to"));
        }
        //投屏的TTS不推送
        if (StringUtils.isNotBlank(clientType) && "TTS".equalsIgnoreCase(step)) {
            return;
        }
        if (data != null && (TranslationModeEnum.ASR.name().equals(step) || TranslationModeEnum.ASR.name().equals(action))) {
            asrSend(session, response);
            return;
        }
        //不是asr套件直接返回
        session.sendText(response.toJSONString());
    }


    /**
     * ASR返回消息处理
     *
     * @param session
     * @param response
     */
    private void asrSend(Session session, JSONObject response) {
        //不需要中间结果
        if (1 == response.getInteger("isLast")) {
            response.put("isLast", true);
            session.sendText(response.toJSONString());
        }
    }
}
