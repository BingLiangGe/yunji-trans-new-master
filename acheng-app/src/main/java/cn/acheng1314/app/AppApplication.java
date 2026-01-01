package cn.acheng1314.app;


import cn.acheng1314.annotations.EnableChengFeignClients;
import cn.acheng1314.annotations.EnableChengSwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringCloudApplication
@EnableChengFeignClients
@EnableChengSwagger2
@ComponentScan(basePackages = {"cn.acheng1314.app", "cn.acheng1314.config", "cn.acheng1314.data", "cn.acheng1314.pay"})
public class AppApplication {
    public static void main(String[] args) {
        SpringApplication.run(AppApplication.class, args);
    }
}
