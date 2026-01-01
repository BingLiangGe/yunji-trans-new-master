package test.base;

import cn.acheng1314.trans.TransApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = {TransApplication.class}, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class JunitBaseRunner {


    @Value("${spring.profiles.active}")
    private String profiles;

    @Test
    public void test(){
        System.out.println(profiles);
    }

}
