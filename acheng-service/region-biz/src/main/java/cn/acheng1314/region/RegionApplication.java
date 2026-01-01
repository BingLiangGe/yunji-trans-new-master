package cn.acheng1314.region;

import cn.acheng1314.annotations.EnableChengFeignClients;
import cn.acheng1314.annotations.EnableChengSwagger2;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringCloudApplication
@EnableChengFeignClients
@EnableChengSwagger2
@MapperScan("cn.acheng1314.region.mapper")
@ComponentScan(basePackages = {"cn.acheng1314.data","cn.acheng1314.region"})
public class RegionApplication {

    public static void main(String[] args) {
        SpringApplication.run(RegionApplication.class, args);
    }
}
