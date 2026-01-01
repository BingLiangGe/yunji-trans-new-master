package com.yunji.ws.autoconfigure;


import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Configuration;

import com.yunji.ws.annotation.EnableWebSocket;
import com.yunji.ws.standard.ServerEndpointExporter;

@EnableWebSocket
@ConditionalOnMissingBean(ServerEndpointExporter.class)
@Configuration
public class NettyWebSocketAutoConfigure {
}
