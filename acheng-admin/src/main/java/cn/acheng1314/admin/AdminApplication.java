package cn.acheng1314.admin;


import cn.acheng1314.annotations.EnableChengFeignClients;
import cn.acheng1314.annotations.EnableChengSwagger2;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringCloudApplication
@EnableChengFeignClients
@EnableChengSwagger2
@ComponentScan(basePackages = {"cn.acheng1314.admin", "cn.acheng1314.config", "cn.acheng1314.data"})
public class AdminApplication {
    public static void main(String[] args) {
        SpringApplication.run(AdminApplication.class, args);
    }
}
