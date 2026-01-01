package cn.acheng1314.user;

import cn.acheng1314.annotations.EnableChengFeignClients;
import cn.acheng1314.annotations.EnableChengSwagger2;
import cn.acheng1314.config.SaltConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.cloud.client.SpringCloudApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringCloudApplication
@EnableChengFeignClients
@EnableChengSwagger2
@MapperScan(value = "cn.acheng1314.user.mapper")
@ComponentScan(basePackages = {"cn.acheng1314.user", "cn.acheng1314.config", "cn.acheng1314.data"})
public class UserApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserApplication.class, args);
    }
}
