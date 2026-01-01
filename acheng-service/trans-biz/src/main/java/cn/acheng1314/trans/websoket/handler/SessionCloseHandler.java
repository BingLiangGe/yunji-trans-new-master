package cn.acheng1314.trans.websoket.handler;

import acheng1314.cn.constants.AuthSignTypeEnum;
import cn.acheng1314.aliyun.OSSClientFactory;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.pay.utils.StringUtils;
import cn.acheng1314.trans.components.DeviceOpenInitComponent;
import cn.acheng1314.trans.components.INettySessionService;
import cn.acheng1314.trans.components.SessionComponent;
import cn.acheng1314.trans.enums.IpRecordTypeEnum;
import cn.acheng1314.trans.ats.wangyou.WangYouSubscriberFactory;
import cn.acheng1314.trans.service.ITransIpRecordService;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import com.alibaba.fastjson.JSONObject;
import io.netty.handler.codec.http.HttpResponseStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

/**
 * 退出连接管理类
 *
 * @author X-TAN
 */
@Slf4j
@Component
public class SessionCloseHandler {

    @Autowired
    private ITransIpRecordService transIpRecordService;

    @Autowired
    private INettySessionService nettySessionService;

    @Autowired
    private SessionComponent sessionComponent;

    @Autowired
    private DeviceOpenInitComponent deviceOpenInitComponent;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private UniqueSessionComponent uniqueSessionComponent;

    @Autowired
    private WangYouSubscriberFactory wangYouSubscriberFactory;

    /**
     * @param session      退出的用户
     * @param nowOnlineNum 剩余在线的人数
     */
    public void handler(Session session, int nowOnlineNum) {
        try {
            String imei = session.getAttribute("imei");
            String screenCode = session.getAttribute("screenCode");
            String clientType = session.getAttribute("clientType");
            AuthSignTypeEnum sdkType = session.getAttribute("sdkType");
            if(StringUtils.isNotBlank(screenCode)){
                String masterDevice = session.getAttribute("master");
                String slaveDevice = session.getAttribute("slave");
                JSONObject message=new JSONObject();
                if(StringUtils.isBlank(masterDevice) || StringUtils.isBlank(slaveDevice)){
                    log.info("监听到有投屏码没有设备信息，直接关闭连接");
                    message.put("code", HttpResponseStatus.NOT_FOUND.code());
                    message.put("msg", "未找到该投屏码相关的设备信息，拒绝连接");
                    session.close();
                    return;
                }
                Session screenSession = sessionComponent.getScreenSession(masterDevice);
                //为了防止在异步执行时线程轮转，这个session 其实已经是重新登录的session
                if(screenSession == session){
                    log.info("投屏用户下线, master：{}, slave：{}",masterDevice,slaveDevice);
                    sessionComponent.offlineScreen(masterDevice);
                    //通知客户端已经下线了
                    message.put("code", 1006);
                    message.put("msg", "The client is offline successfull.");
                    session.sendText(message.toJSONString());
                    session.close();
                }
                return;
            }

            if (StringUtils.isBlank(imei) || StringUtils.isBlank(clientType)) return;
            String sessionId = session.id().asLongText();
            log.info("用户：deviceTag：{}，sessionShortId：{}，关闭链接，登录客户端：{}，剩余在线：{}", session.channel().id().asShortText(), imei, clientType, nowOnlineNum);
            //移除客户端上线标记
            uniqueSessionComponent.close(imei, clientType);
            //移除该连接的OSS连接
            OSSClientFactory.remove(session.channel().id().asLongText());
            //IP上下线业务
            transIpRecordService.conOnlineUser(session.getAttribute("ip"), IpRecordTypeEnum.TRANS, imei, sessionId);
            //移除管理组中的session
            nettySessionService.removeSession(sessionId);
            //多端session管理
            sessionComponent.offline(imei, clientType, sessionId);
            //如果session并未被覆盖，下线需要删除对应的缓存记录
            Object cacheSessionId = redisTemplate.opsForHash().get(RedisPrefixKey.sessionMapKey(), imei);
            if (cacheSessionId != null && sessionId.equals(cacheSessionId.toString())) {
                //删除当前设备号对应sessionId
                redisTemplate.opsForHash().delete(RedisPrefixKey.sessionMapKey(), imei);
            }
            //如果传入的imei为设备号移除初始化状态
            if (AuthSignTypeEnum.DEVICE.equals(sdkType)) deviceOpenInitComponent.removeStatus(imei);
            //移除网优RASR直连
            wangYouSubscriberFactory.deleteSubscriber(sessionId);
            session.close();
        } catch (Exception e) {
            log.error("出现异常", e);
        }

    }
}
