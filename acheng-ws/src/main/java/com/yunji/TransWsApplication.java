package com.yunji;

import cn.acheng1314.annotations.EnableChengFeignClients;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringCloudApplication
@EnableAsync
@EnableChengFeignClients
@ComponentScan(basePackages = {"cn.acheng1314", "com.yunji"})
public class TransWsApplication {

    public static void main(String[] args) {
        SpringApplication.run(TransWsApplication.class, args);
    }

}
