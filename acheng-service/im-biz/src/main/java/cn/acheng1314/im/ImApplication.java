package cn.acheng1314.im;

import cn.acheng1314.annotations.EnableChengFeignClients;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringCloudApplication
@EnableChengFeignClients
@MapperScan(value = "cn.acheng1314.im.mapper")
@ComponentScan(basePackages = {"cn.acheng1314.im", "cn.acheng1314.data","cn.acheng1314.rabbitmq"})
@EnableAsync
@EnableScheduling
public class ImApplication {

    public static void main(String[] args) {
        SpringApplication.run(ImApplication.class, args);
    }

}