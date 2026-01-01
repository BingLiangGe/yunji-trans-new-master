package cn.acheng1314.xiaoniu.wangyou;

import acheng1314.cn.exceptions.NotFoundException;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.xiaoniu.wangyou.model.AuthRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WangYouSubscriberFactory {

    @Autowired
    private WangYouProperty property;

    /**
     * 订阅者容器
     */
    private final Map<String, WangYouSubscriber> subscribers = new ConcurrentHashMap<>(200);

    /**
     * 创建连接
     *
     * @param session 客户端ws管道
     * @param imei    客户端设备号
     * @param sdkType 设备类型 device-设备，mobile-手机
     */
    public void createSubscriber(Session session, String imei, String sdkType) {
        session.setAttribute("imei", imei);
        session.setAttribute("sdkType", sdkType);
        AuthRequest authRequest = new AuthRequest();
        authRequest.setImei(imei);
        authRequest.setAppPackage("com.magic.sdk");
        authRequest.setAndroid(23);
        authRequest.setWidth(240);
        authRequest.setHeight(320);
        authRequest.setAppVer("1.0");
        authRequest.setAppName("Sdk_test");
        authRequest.setAndroid_id("c8e196142d1c6358");
        WangYouSubscriber subscriber = WangYouSubscriber.init(authRequest, session, property.getAppId(), property.getApiKey(), property.getUrl(), property.getTokenHost());
        subscribers.put(session.id().asLongText(), subscriber);
    }

    /**
     * 获取连接
     *
     * @param sessionId 客户端sessionId
     * @return
     */
    public WangYouSubscriber getSubscriber(String sessionId) {
        WangYouSubscriber subscriber = subscribers.get(sessionId);
        if (null == subscriber) throw new NotFoundException("未找到对应客户端id：{}的网优连接！");
        return subscriber;
    }

    /**
     * 销毁连接
     *
     * @param sessionId 客户端sessionId
     */
    public void deleteSubscriber(String sessionId) {
        WangYouSubscriber subscriber = subscribers.remove(sessionId);
        subscriber.close();
    }
}
