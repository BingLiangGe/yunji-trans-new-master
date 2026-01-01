package cn.acheng1314.device;


import cn.acheng1314.annotations.EnableChengFeignClients;
import cn.acheng1314.annotations.EnableChengSwagger2;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringCloudApplication
@EnableChengFeignClients
@EnableChengSwagger2
@MapperScan("cn.acheng1314.device.mapper")
@ComponentScan(basePackages = {"cn.acheng1314.data", "cn.acheng1314.device", "cn.acheng1314.pay"})
@EnableScheduling
public class DeviceApplication {
    public static void main(String[] args) {
        SpringApplication.run(DeviceApplication.class, args);
    }
}
