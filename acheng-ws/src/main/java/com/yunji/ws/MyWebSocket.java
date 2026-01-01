package com.yunji.ws;


import com.yunji.ws.annotation.*;
import com.yunji.ws.dto.ControlDTO;
import com.yunji.ws.pojo.ParameterMap;
import com.yunji.ws.pojo.Session;
import com.yunji.ws.service.IMessageProcessService;
import com.alibaba.fastjson.JSONObject;
import io.netty.handler.codec.http.HttpHeaders;
import io.netty.handler.timeout.IdleStateEvent;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.net.InetSocketAddress;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@ServerEndpoint()
@Component
@Slf4j
public class MyWebSocket {

    private Session session;
    private HttpHeaders headers;

    /**
     * 添加并发支持的计数器
     */
    private static AtomicInteger conNum = new AtomicInteger();

    private List<byte[]> asrBytes = new ArrayList<>();

    @Autowired
    private IMessageProcessService messageProcessService;

    @OnOpen
    public void onOpen(Session session, HttpHeaders headers, ParameterMap parameterMap) throws NoSuchAlgorithmException {
        this.session = session;
        this.headers = headers;
        log.info(session.channel().id() + "建立连接");
        //计数加1
        conNum.incrementAndGet();

    }

    @OnClose
    public void onClose(Session session) {
        log.info(session.channel().id() + "关闭连接!");
        //计数 -1
        conNum.decrementAndGet();
        //关闭 channel
        session.close();
    }

    @SneakyThrows
    @OnError
    public void onError(Session session, Throwable throwable) {
        throwable.printStackTrace();
        log.info(session.channel().id() + "异常!");
        //异常就关闭
        onClose(session);
    }

    @OnMessage
    public void onMessage(Session session, String message) {
        log.info("统计 -> 当前进入数据：{}，用户：{}", message, session.id().asLongText());

        ControlDTO controlDto = JSONObject.parseObject(message, ControlDTO.class);

        //接受到请求才处理
        String requestFlag = "request";
        if (requestFlag.equalsIgnoreCase(controlDto.getMethod())) {
            //处理请求
            messageProcessService.processMessage(session, message);
        }else {
            messageProcessService.sendValidFailedMsg(session, "上送消息内容错误！");
        }
    }

    @OnBinary
    public void onBinary(Session session, byte[] bytes) {

    }

    @OnEvent
    public void onEvent(Session session, Object evt) {
        if (evt instanceof IdleStateEvent) {
            IdleStateEvent idleStateEvent = (IdleStateEvent) evt;
            switch (idleStateEvent.state()) {
                case READER_IDLE:
                    System.out.println("read idle");
                    break;
                case WRITER_IDLE:
                    System.out.println("write idle");
                    break;
                case ALL_IDLE:
                    System.out.println("all idle");
                    break;
                default:
                    break;
            }
        }
    }


    public String getClientIp() {

        HttpHeaders hh = this.headers;
        String ip = hh.get("x-forwarded-for");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = hh.get("Proxy-Client-IP");
        }

        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {

            ip = hh.get("WL-Proxy-Client-IP");

        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            InetSocketAddress insocket = (InetSocketAddress) session.channel().remoteAddress();
            ip = insocket.getAddress().getHostAddress();
        }
        //为什么会有这一步，因为经过多层代理后会有多个代理，取第一个ip地址就可以了
        if (ip.trim().contains(",")) {
            String[] ips = ip.split(",");
            ip = ips[0];
        }
        return ip;
    }
}
