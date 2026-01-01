package cn.acheng1314.push;

import cn.acheng1314.annotations.EnableChengFeignClients;
import cn.acheng1314.annotations.EnableChengSwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.context.annotation.ComponentScan;

@SpringCloudApplication
@EnableChengSwagger2
@EnableChengFeignClients
@ComponentScan(basePackages = {"cn.acheng1314.sms", "cn.acheng1314.data", "cn.acheng1314.push"})
public class PushApplication {
    public static void main(String[] args) {
        SpringApplication.run(PushApplication.class, args);
    }
}
