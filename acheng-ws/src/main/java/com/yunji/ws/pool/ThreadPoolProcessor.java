package com.yunji.ws.pool;


import com.yunji.ws.pojo.Session;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Slf4j
@AllArgsConstructor
public class ThreadPoolProcessor {


    @Async("taskExecutor")
    public void ping(Session session) throws IOException {

    }
}
