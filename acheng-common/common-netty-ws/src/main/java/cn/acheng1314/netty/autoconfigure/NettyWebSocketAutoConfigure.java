package cn.acheng1314.netty.autoconfigure;


import cn.acheng1314.netty.annotation.EnableWebSocket;
import cn.acheng1314.netty.standard.ServerEndpointExporter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Configuration;

@EnableWebSocket
@ConditionalOnMissingBean(ServerEndpointExporter.class)
@Configuration
public class NettyWebSocketAutoConfigure {
}
