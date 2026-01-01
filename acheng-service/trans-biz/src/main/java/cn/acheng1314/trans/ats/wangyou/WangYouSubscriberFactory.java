package cn.acheng1314.trans.ats.wangyou;

import acheng1314.cn.constants.AuthSignTypeEnum;
import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.model.WangYouyAuthRequest;
import cn.acheng1314.device.dto.WangYouConfigRenewalDTO;
import cn.acheng1314.device.entity.DeviceWangYouConfig;
import cn.acheng1314.device.feign.RemoteDeviceWangYouConfigApi;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.components.YunjiPoolComponent;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheComponentV5;
import cn.acheng1314.trans.websoket.direct.property.WangYouProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.security.SignatureException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Component
public class WangYouSubscriberFactory {

    @Autowired
    private WangYouProperty property;

    /**
     * ws最大连接数
     */
    private final Integer maxConnectionCount = 200;

    private final AtomicInteger connectionCount = new AtomicInteger(0);

    /**
     * 订阅者容器
     */
    private final Map<String, WangYouSubscriber> subscribers = new ConcurrentHashMap<>(200);

    @Autowired
    private RemoteDeviceWangYouConfigApi remoteDeviceWangYouConfigApi;

    @Autowired
    private YunjiPoolComponent component;

    @Autowired
    private RequestCacheComponentV5 cacheComponent;

    /**
     * token使用续期 5分钟续期一次token使用权
     */
    @Scheduled(cron = "0 0/5 * * * ?")
    public void renewal() {
        List<String> collect = subscribers.values().stream().filter(subscriber -> AuthSignTypeEnum.MOBILE.equals(subscriber.getSdkType())).map(WangYouSubscriber::getImei).collect(Collectors.toList());
        WangYouConfigRenewalDTO wangYouConfigRenewalDTO = new WangYouConfigRenewalDTO();
        wangYouConfigRenewalDTO.setImeis(collect);
        remoteDeviceWangYouConfigApi.renewal(wangYouConfigRenewalDTO);
    }

    /**
     * 构建网优Token请求参数实体
     *
     * @param imei
     * @param request
     * @return
     */
    private WangYouyAuthRequest getAuthInfo(String imei, WangYouyAuthRequest request) {
        if (null == request) {
            ResponseWrap<DeviceWangYouConfig> response = remoteDeviceWangYouConfigApi.getConfig();
            if (HttpStatus.OK.value() == response.getCode()) {
                DeviceWangYouConfig config = response.getData();
                return WangYouyAuthRequest.builder(config.getImei(), config.getAppPackage(), config.getAppVer(), config.getAppName(), config.getAndroidId(), config.getWidth(), config.getHeight(), config.getAndroid());
            } else throw new BusinessException(response.getMsg());
        } else return WangYouyAuthRequest.builderByDevice(imei, request);
    }

    /**
     * 创建连接
     * 使用DCL防止并发连接出现超出连接的情况
     *
     * @param session 客户端ws管道
     * @param request 网优授权参数 (可空)
     */
    public void createSubscriber(Session session, WangYouyAuthRequest request) throws SignatureException {
        if (connectionCount.get() < maxConnectionCount) {
            synchronized (session.id().asLongText()) {
                if (connectionCount.get() < maxConnectionCount) {
                    WangYouyAuthRequest authInfo = getAuthInfo(session.getAttribute("imei"), request);
                    String token = WangYouUtil.requestToken(authInfo, property.getAppId(), property.getTokenHost());
                    WangYouSubscriber subscriber = WangYouSubscriber.init(authInfo.getImei(), token, session, property.getAppId(), property.getApiKey(), property.getUrl(), component, cacheComponent);
                    subscribers.put(session.id().asLongText(), subscriber);
                    connectionCount.incrementAndGet();
                }
            }
        }
    }

    /**
     * 获取连接
     *
     * @param sessionId 客户端sessionId
     * @return
     */
    public WangYouSubscriber getSubscriber(String sessionId) {
        WangYouSubscriber subscriber = subscribers.get(sessionId);
        if (null == subscriber) throw new NotFoundException("未找到对应客户端的模型连接！");
        return subscriber;
    }

    /**
     * 销毁连接
     *
     * @param sessionId 客户端sessionId
     */
    public void deleteSubscriber(String sessionId) {
        connectionCount.decrementAndGet();
        WangYouSubscriber subscriber = subscribers.remove(sessionId);
        if (null != subscriber) {
            remoteDeviceWangYouConfigApi.recover(subscriber.getImei());
            subscriber.close();
        }
    }
}
