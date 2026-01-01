package cn.acheng1314.tranTest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class TransTest {

    public static void main(String[] args) {
        SpringApplication.run(TransTest.class, args);
    }
}
