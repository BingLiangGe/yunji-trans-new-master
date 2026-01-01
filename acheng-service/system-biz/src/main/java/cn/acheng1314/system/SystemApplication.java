package cn.acheng1314.system;

import cn.acheng1314.annotations.EnableChengFeignClients;
import cn.acheng1314.annotations.EnableChengSwagger2;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.SpringCloudApplication;

@SpringCloudApplication
@EnableChengFeignClients
@EnableChengSwagger2
@MapperScan(value = "cn.acheng1314.system.mapper")
public class SystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(SystemApplication.class, args);
    }
}
