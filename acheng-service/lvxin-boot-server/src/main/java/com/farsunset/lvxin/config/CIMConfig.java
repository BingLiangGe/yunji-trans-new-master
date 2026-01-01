package com.farsunset.lvxin.config;

import com.farsunset.cim.sdk.server.handler.CIMNioSocketAcceptor;
import com.farsunset.cim.sdk.server.handler.CIMRequestHandler;
import com.farsunset.cim.sdk.server.model.CIMSession;
import com.farsunset.cim.sdk.server.model.SentBody;
import com.farsunset.lvxin.cim.handler.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.Resource;
import java.util.HashMap;

@Configuration
public class CIMConfig implements CIMRequestHandler, ApplicationListener<ApplicationStartedEvent> {

    private static final HashMap<String, Class<? extends CIMRequestHandler>> APP_HANDLER_MAP = new HashMap<>();

    static {
        /*
         * 账号绑定handler
         */
        APP_HANDLER_MAP.put("client_bind", BindHandler.class);
        /*
         * 连接关闭handler
         */
        APP_HANDLER_MAP.put("client_closed", SessionClosedHandler.class);
        /*
         * 上传定位handler
         */
        APP_HANDLER_MAP.put("client_cycle_location", LocationHandler.class);
        /*
         * 修改信息handler
         */
        APP_HANDLER_MAP.put("client_modify_profile", ModifyProfileHandler.class);
        /*
         * 修改头像handler
         */
        APP_HANDLER_MAP.put("client_modify_logo", ModifyLogoHandler.class);

        APP_HANDLER_MAP.put("client_message", ClientMessageHandler.class);
    }

    @Resource
    private ApplicationContext applicationContext;

    @Bean(destroyMethod = "destroy")
    public CIMNioSocketAcceptor getNioSocketAcceptor(@Value("${cim.app.port}") int port, @Value("${cim.web.port}") int webPort) {
        return new CIMNioSocketAcceptor.Builder()
                .setAppPort(port)
                .setWebsocketPort(webPort)
                .setOuterRequestHandler(this)
                .build();
    }

    @Override
    public void process(CIMSession session, SentBody body) {

        CIMRequestHandler handler = findHandlerByKey(body.getKey());

        if (handler == null) {
            return;
        }

        handler.process(session, body);

    }

    private CIMRequestHandler findHandlerByKey(String key) {
        Class<? extends CIMRequestHandler> handlerClass = APP_HANDLER_MAP.get(key);
        if (handlerClass == null) {
            return null;
        }
        return applicationContext.getBean(handlerClass);
    }


    /**
     * springboot启动完成之后再启动cim服务的，避免服务正在重启时，客户端会立即开始连接导致意外异常发生.
     */
    @Override
    public void onApplicationEvent(ApplicationStartedEvent applicationStartedEvent) {
        applicationContext.getBean(CIMNioSocketAcceptor.class).bind();
    }
}