package cn.acheng1314.trans.websoket.v5.component;

import cn.acheng1314.netty.pojo.Session;
import com.alibaba.fastjson.JSON;
import lombok.Getter;

@Getter
public class RequestCacheModelV5 {

    private Session session;

    private String model;

    private Long startTime;

    private RequestCacheModelV5() {
    }

    public static RequestCacheModelV5 builder(Session session, Object model, Long startTime) {
        RequestCacheModelV5 cacheModel = new RequestCacheModelV5();
        cacheModel.session = session;
        cacheModel.model = JSON.toJSONString(model);
        cacheModel.startTime = startTime;
        return cacheModel;
    }
}
