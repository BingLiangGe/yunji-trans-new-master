package cn.acheng1314.trans.websoket;

import acheng1314.cn.constants.AuthSignTypeEnum;
import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.exceptions.SignAuthException;
import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.im.enums.ImClientTypeEnum;
import cn.acheng1314.netty.annotation.*;
import cn.acheng1314.netty.pojo.ParameterMap;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.translation.common.enums.TTSGenderEnum;
import cn.acheng1314.trans.websoket.handler.BinaryHandlerBuilder;
import cn.acheng1314.trans.websoket.handler.MessageHandlerBuilder;
import cn.acheng1314.trans.websoket.handler.SessionCloseHandler;
import cn.acheng1314.trans.websoket.handler.SessionOpenBuilder;
import com.alibaba.fastjson.JSONObject;
import io.netty.handler.codec.http.HttpHeaders;
import io.netty.handler.timeout.IdleStateEvent;
import lombok.Getter;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@Component
@ServerEndpoint(
        port = 5668
)
public class MyWebSocket {

    /**
     * 添加并发支持的计数器
     */
    @Getter
    private static final AtomicInteger conNum = new AtomicInteger();

    @Autowired
    private SessionOpenBuilder sessionOpenBuilder;

    @Autowired
    private SessionCloseHandler sessionCloseHandler;

    @Autowired
    private MessageHandlerBuilder messageHandlerBuilder;

    @Autowired
    private BinaryHandlerBuilder binaryHandlerBuilder;

    private void sendFailMsg(Session session, Integer code, String msg) {
        session.sendText(ResponseWrap.instance().init(code, msg).toJSONString());
        session.flush();
        session.close();
    }


    /**
     * 连接建立事件
     *
     * @param session
     * @param headers
     * @param parameterMap
     * @doto
     */
    @OnOpen
    public void onOpen(Session session, HttpHeaders headers, ParameterMap parameterMap) {
        log.info("新用户加入，请求建立链接，sessionShortId：{}，当前在线：{}，请求头：{}，请求内容：{}", session.channel().id().asShortText(), conNum.incrementAndGet(), headers.toString(), JSONObject.toJSONString(parameterMap));
        String imei = parameterMap.getParameter("deviceTag");
        imei = StringUtils.isBlank(imei) ? parameterMap.getParameter("imei") : imei;//手机号/设备号
        String vs = parameterMap.getParameter("vs");//SDK版本号
        String sign = parameterMap.getParameter("sign");//sdk鉴权信息
        String version = parameterMap.getParameter("sdkVersion"); //接口版本
        String mode = parameterMap.getParameter("mode"); // 接入模式是否支持网优的RASR直连
        AuthSignTypeEnum sdkType = AuthSignTypeEnum.getEnum(parameterMap.getParameter("sdkType"));
        String clientType = parameterMap.getParameter("clientType");
        sdkType = null != sdkType ? sdkType : AuthSignTypeEnum.DEVICE; // 如果没有sdkType默认为DEVICE
        String screenCode = parameterMap.getParameter("screenCode");
        String timestamp = parameterMap.getParameter("timestamp");
        //如果有投屏码直接将投屏码设置为 imei 用于过判断
        if(StringUtils.isNotBlank(screenCode)){
            imei = screenCode;
        }
        try {
            ImClientTypeEnum.ImClientParentTypeEnum clientTypeEnum = ImClientTypeEnum.getClientTypeParentEnum(StringUtils.isNotBlank(clientType) ? clientType : ImClientTypeEnum.XX.name());
            sessionOpenBuilder
                    .check(StringUtils.isBlank(imei), "imei不能为空")
                    .addOrSetAttribute(session, "ttsGender", StringUtils.isNotBlank(parameterMap.getParameter("ttsGender")) ? parameterMap.getParameter("ttsGender") : TTSGenderEnum.WOMAN.name()) // 重写保存元素
                    .addOrSetAttribute(session, "wyToken", parameterMap.getParameter("token"))
                    .addOrSetAttribute(session, "clientType", clientTypeEnum.name())
                    .addOrSetAttribute(session, "binary", parameterMap.getParameter("binary"))
                    .addOrSetAttribute(session, "imei", imei)
                    .addOrSetAttribute(session, "sdkType", sdkType)
                    .addOrSetAttribute(session, "version", version)
                    .addOrSetAttribute(session, "mode", mode)
                    .addOrSetAttribute(session, "screenCode", screenCode)
                    .addOrSetAttribute(session, "timestamp", timestamp)
                    .uniqueCheck(session)// 分布式连接唯一检查
                    .sdkAuth(session, vs, sign, sdkType, imei, mode) // sdk授权认证
                    .ipResolution(session, headers) // 解析并获取客户端ip
                    .init(session);//异步初始化连接所需业务
        } catch (ValidFailedException | BusinessException e) {
            sendFailMsg(session, HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (SignAuthException e) {
            sendFailMsg(session, e.getSignErrorCodeEnum().getCode(), e.getSignErrorCodeEnum().getMsg());
        } catch (Exception e) {
            log.error("发生异常:", e);
            sendFailMsg(session, HttpStatus.INTERNAL_SERVER_ERROR.value(), "连接退出，服务繁忙！");
        }
    }

    /**
     * 连接退出事件
     *
     * @param session
     */
    @OnClose
    public void onClose(Session session) {
        sessionCloseHandler.handler(session, conNum.decrementAndGet()); //异步关闭连接
    }

    /**
     * 接受到字符串消息
     *
     * @param session
     * @param message
     */
    @OnMessage
    public void onMessage(Session session, String message) {
        try {
            // 检查初始化是否完成
            messageHandlerBuilder.invoke(session, message); //异步执行消息逻辑
        } catch (Exception e) {
            log.error("发生异常:", e);
        }
    }

    /**
     * 接收到二进制流消息
     *
     * @param session
     * @param bytes
     */
    @OnBinary
    public void onBinary(Session session, byte[] bytes) {
        try {
            // 检查初始化是否完成
            binaryHandlerBuilder.invoke(session, bytes); //异步执行消息逻辑
        } catch (Exception e) {
            log.error("发生异常:", e);
        }
    }

    /**
     * 异常事件
     *
     * @param session
     * @param throwable
     */
    @OnError
    @SneakyThrows
    public void onError(Session session, Throwable throwable) {
        log.error("发生异常，{}", session.channel().id().asLongText(), throwable);
        session.flush();
        session.close();
    }

    @OnEvent
    public void onEvent(Session session, Object evt) {
        if (evt instanceof IdleStateEvent) {
            IdleStateEvent idleStateEvent = (IdleStateEvent) evt;
            switch (idleStateEvent.state()) {
                case READER_IDLE:
                    log.info("read idle");
                    break;
                case WRITER_IDLE:
                    log.info("write idle");
                    break;
                case ALL_IDLE:
                    log.info("all idle");
                    break;
                default:
                    break;
            }
        }
    }
}
