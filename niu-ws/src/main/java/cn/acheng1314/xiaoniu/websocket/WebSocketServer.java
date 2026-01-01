package cn.acheng1314.xiaoniu.websocket;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.netty.annotation.*;
import cn.acheng1314.netty.pojo.ParameterMap;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.xiaoniu.component.SessionComponent;
import cn.acheng1314.xiaoniu.service.WangYouAsrRouteService;
import cn.acheng1314.xiaoniu.wangyou.WangYouSubscriberFactory;
import com.alibaba.fastjson.JSONObject;
import io.netty.handler.codec.http.HttpHeaders;
import lombok.Getter;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

@ServerEndpoint(
        port = 6678,
        value = "/"
)
@Component
@Slf4j
public class WebSocketServer {

    @Autowired
    private WangYouAsrRouteService wangYouAsrRouteService;

    @Autowired
    private WangYouSubscriberFactory factory;

    @Autowired
    private SessionComponent sessionComponent;

    /**
     * 添加并发支持的计数器
     */
    @Getter
    private static final AtomicInteger conNum = new AtomicInteger();

    @OnOpen
    public void onOpen(Session session, HttpHeaders headers, ParameterMap parameterMap) {
        log.info("新用户加入，请求建立链接，sessionId：{}，当前在线：{}，请求头：{}，请求内容：{}", session.channel().id().asShortText(), conNum.incrementAndGet(), headers.toString(), JSONObject.toJSONString(parameterMap));
        String imei = parameterMap.getParameter("imei");
        String sdkType = parameterMap.getParameter("sdkType");
        if (StringUtils.isBlank(imei))
            session.sendText(ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "imei不能为空").toJSONString());
        if (StringUtils.isBlank(imei))
            session.sendText(ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "sdkType不能为空").toJSONString());
        try {
            factory.createSubscriber(session, imei, sdkType);
        } catch (BusinessException e) {
            log.error("连接异常：", e);
            session.sendText(ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, e.getMessage()).toJSONString());
        } catch (Exception e) {
            log.error("连接异常：", e);
            session.sendText(ResponseWrap.instance().initHttpCode(HttpStatus.INTERNAL_SERVER_ERROR, "服务异常").toJSONString());
        }
    }

    @OnClose
    public void onClose(Session session) {
        factory.deleteSubscriber(session.id().asLongText());
        //计数 -1
        log.info("用户退出连接，sessionId：{}，当前在线：{}", session.channel().id().asShortText(), conNum.decrementAndGet());
        session.close();
    }

    @SneakyThrows
    @OnError
    public void onError(Session session, Throwable throwable) {
        throwable.printStackTrace();
        log.error(session.channel().id().asLongText() + "异常!");
        //异常就关闭
        session.flush();
        session.close();
    }

    @OnMessage
    public void onMessage(Session session, String message) {
        try {
            wangYouAsrRouteService.route(session, message);
        } catch (Exception e) {
            log.error("请求失败：", e);
            sessionComponent.fail(session, e);
        }
    }

    @OnBinary
    public void onBinary(Session session, byte[] bytes) {
        wangYouAsrRouteService.doing(session.id().asLongText(), bytes);
    }
}
