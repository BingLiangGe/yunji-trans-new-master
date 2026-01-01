package com.yunji;

import cn.acheng1314.annotations.EnableChengFeignClients;
import cn.acheng1314.annotations.EnableChengSwagger2;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringCloudApplication
@MapperScan(basePackages = "com.yunji.mapper")
@EnableChengFeignClients
@EnableChengSwagger2
@ComponentScan(basePackages = {"com.yunji", "cn.acheng1314.aliyun", "cn.acheng1314.push", "cn.acheng1314.data"})
public class LeChatApplication {

    public static void main(String[] args) {
        SpringApplication.run(LeChatApplication.class, args);
    }

}
