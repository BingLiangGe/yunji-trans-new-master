package cn.acheng1314.multimedia;

import cn.acheng1314.annotations.EnableChengFeignClients;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.context.annotation.ComponentScan;

@SpringCloudApplication
@EnableEurekaClient
@MapperScan(basePackages = "cn.acheng1314.multimedia.mapper")
@ComponentScan(basePackages = {"cn.acheng1314.multimedia", "cn.acheng1314.data"})
@EnableChengFeignClients
public class MultimediaApplication {

    public static void main(String[] args) {
        SpringApplication.run(MultimediaApplication.class, args);
    }

}
