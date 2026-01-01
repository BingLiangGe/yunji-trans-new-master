package cn.acheng1314.trans;

import cn.acheng1314.annotations.EnableChengFeignClients;
import cn.acheng1314.annotations.EnableChengSwagger2;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.components.SessionComponent;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Component;
import sun.misc.Signal;
import sun.misc.SignalHandler;

import java.util.Collection;
import java.util.Map;

@SpringCloudApplication
@EnableChengFeignClients
@EnableChengSwagger2
@MapperScan(value = "cn.acheng1314.trans.mapper")
@ComponentScan(basePackages = {"cn.acheng1314.trans", "cn.acheng1314.alefen"
        , "cn.acheng1314.google", "cn.acheng1314.microsoft", "cn.acheng1314.baidu"
        , "cn.acheng1314.youdao", "cn.acheng1314.niu", "cn.acheng1314.data"
        , "cn.acheng1314.netty.config", "cn.acheng1314.pay", "cn.acheng1314.iflytek", "cn.acheng1314.rabbitmq", "cn.acheng1314.opus"})
@EnableAsync
@EnableScheduling
public class TransApplication {

    public static void main(String[] args) {
        SpringApplication.run(TransApplication.class, args);
    }


    @Slf4j
    @Component
    static final class ShutDownListener implements ApplicationRunner {

        @Autowired
        private SessionComponent sessionComponent;



        @Override
        public void run(ApplicationArguments args){
            //监听信号量触发关闭jvm的钩子程序
            Signal signal=new Signal("TERM"); //kill -15 pid
            Signal.handle(signal, new SignalHandler() {
                @Override
                public void handle(Signal signal) {
                    log.info("signal handle：{}",signal.getName());
                    System.exit(0);
                }
            });


            Thread shutdown=new Thread(()->{
                Map<String, Session> allSession = sessionComponent.getAllSession();
                Map<String, Session> screenAllSession = sessionComponent.getScreenAllSession();
                log.info("当前还有：{} 个WS连接在线",allSession.size());
                log.info("正在关闭应用程序，准备断开所有的WS连接。");
                Collection<Session> values = allSession.values();
                for (Session value : values) {
                    value.close();
                }
                log.info("下线投屏连接: {}",screenAllSession.size());
                for (Session value : screenAllSession.values()) {
//                    JSONObject message=new JSONObject();
//                    message.put("code", 203);
//                    message.put("msg", "服务重启，主动关闭连接");
//                    value.sendText(message.toJSONString());
                    value.close();
                }
            });
            Runtime.getRuntime().addShutdownHook(shutdown);
        }
    }

}