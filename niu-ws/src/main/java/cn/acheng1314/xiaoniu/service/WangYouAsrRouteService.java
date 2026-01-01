package cn.acheng1314.xiaoniu.service;

import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.xiaoniu.component.SessionComponent;
import cn.acheng1314.xiaoniu.model.AsrRequest;
import cn.acheng1314.xiaoniu.wangyou.WangYouSubscriberFactory;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class WangYouAsrRouteService {

    @Autowired
    private WangYouSubscriberFactory factory;

    @Autowired
    private SessionComponent sessionComponent;

    /**
     * 请求路由
     *
     * @param session 客户端管道
     * @param message 客户端消息
     */
    public void route(Session session, String message) {
        AsrRequest request = JSON.parseObject(message, AsrRequest.class);
        String sessionId = session.id().asLongText();
        if (StringUtils.isBlank(request.getFlag())) sessionComponent.fail(session, HttpStatus.BAD_REQUEST, "flag不能为空");
        if (!("START".equalsIgnoreCase(request.getFlag()) || "END".equalsIgnoreCase(request.getFlag())))
            sessionComponent.fail(session, HttpStatus.BAD_REQUEST, "flag错误");
        switch (request.getFlag()) {
            case "start": {
                if (StringUtils.isBlank(request.getFormat()))
                    sessionComponent.fail(session, HttpStatus.BAD_REQUEST, "format不能为空");
                if (StringUtils.isBlank(request.getSeq()))
                    sessionComponent.fail(session, HttpStatus.BAD_REQUEST, "seq不能为空");
                factory.getSubscriber(sessionId).start(request);
                break;
            }
            case "end": {
                factory.getSubscriber(sessionId).end();
                break;
            }
            default:
                throw new BusinessException("错误的指令");
        }
    }

    /**
     * @param sessionId sessionId
     * @param bytes     音频流
     */
    public void doing(String sessionId, byte[] bytes) {
        try {
            factory.getSubscriber(sessionId).send(bytes);
        } catch (Exception e) {
            log.error("系统异常：", e);
        }
    }
}
