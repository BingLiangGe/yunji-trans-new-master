package cn.acheng1314.trans.websoket.handler;

import acheng1314.cn.constants.AuthSignTypeEnum;
import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.AuthSignModel;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.device.vo.DeviceMatchVO;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.ats.wangyou.WangYouSubscriberFactory;
import cn.acheng1314.trans.components.DeviceOpenInitComponent;
import cn.acheng1314.trans.components.SessionComponent;
import cn.acheng1314.trans.enums.IpRecordTypeEnum;
import cn.acheng1314.trans.service.ITransIpRecordService;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import com.alibaba.fastjson.JSONObject;
import io.netty.handler.codec.http.HttpHeaders;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.security.SignatureException;

/**
 * 建连构建者管理类
 * 是一个spring的多例类，必须声明是多例bean
 * proxyMode代表在注入使用的时候，是使用的代理类
 *
 * @author X-TAN
 */
@Slf4j
@Component
public class SessionOpenBuilder {

    @Autowired
    private ITransIpRecordService transIpRecordService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private SessionComponent sessionComponent;

    @Autowired
    private DeviceOpenInitComponent deviceOpenInitComponent;

    @Autowired
    private IPComponent ipComponent;

    @Autowired
    private UniqueSessionComponent uniqueSessionComponent;

    @Autowired
    private WangYouSubscriberFactory factory;

    @Autowired
    private SDKAuthHandler sdkAuthHandler;

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    /**
     * 用于校验连接时差是否超过2个小时，如果超过两个小时不允许连接
     */
    private static final long intervalTime = 2 * 60 * 60 * 1000L;


    /**
     * sdk授权
     *
     * @param session 客户端session
     * @param vs      sdk版本号
     * @param sign    sdk密文
     * @param sdkType sdk类型
     * @param imei    手机号/设备号
     * @return
     * @throws SignatureException
     */
    public SessionOpenBuilder sdkAuth(Session session, String vs, String sign, AuthSignTypeEnum sdkType, String imei, String mode) throws SignatureException {
        if (StringUtils.isNotBlank(vs)) {
            if (StringUtils.isBlank(sign)) throw new ValidFailedException("sign不能为空");
            if (null == sdkType) throw new ValidFailedException("sdkType不能为空");
            if (StringUtils.isBlank(imei)) throw new ValidFailedException("手机号或者设备号不能为空！");
            AuthSignModel handler = sdkAuthHandler.handler(vs, imei, sdkType, sign);
            addOrSetAttribute(session, "version", handler.getApiVersion());
            //支持网优直连
//            if ("direct".equalsIgnoreCase(mode)) {
//                if (AuthSignTypeEnum.MOBILE.equals(sdkType) || AuthSignTypeEnum.TWS.equals(sdkType))
//                    factory.createSubscriber(session, null);
//                if (AuthSignTypeEnum.DEVICE.equals(sdkType)) factory.createSubscriber(session, handler.getTokenModel());
//            }
        }
        return this;
    }


    public SessionOpenBuilder check(boolean predicate, String message) {
        if (predicate) throw new ValidFailedException(message);
        return this;
    }

    /**
     * 添加或重写session缓存
     *
     * @param key   参数key
     * @param value 序列化参数
     * @return
     */
    public SessionOpenBuilder addOrSetAttribute(Session session, String key, Serializable value) {
        session.setAttribute(key, value);
        return this;
    }

    /**
     * 根据请求头获取客户端IP
     *
     * @param headers
     * @return
     */
    public SessionOpenBuilder ipResolution(Session session, HttpHeaders headers) {
        String clientIp = ipComponent.getClientIp(session, headers);
        String imei = session.getAttribute("imei");
        AuthSignTypeEnum sdkType = session.getAttribute("sdkType");
        if (StringUtils.isNotBlank(clientIp) && AuthSignTypeEnum.DEVICE.equals(sdkType)) {
            session.setAttribute("ip", clientIp);
            //记录ip相关信息
            transIpRecordService.saveByAsync(clientIp, IpRecordTypeEnum.TRANS, imei, true, null, session.id().asLongText());
        }
        return this;
    }

    /**
     * 分布式连接唯一检查
     *
     * @return
     */
    public SessionOpenBuilder uniqueCheck(Session session) {
        uniqueSessionComponent.uniqueCheck(session);
        return this;
    }

    /**
     * 链接异步初始化操作
     *
     * @return
     */
    public void init(Session session) {
        JSONObject result = new JSONObject();
        //投屏码连接
        String screenCode = session.getAttribute("screenCode");
        AuthSignTypeEnum sdkType = session.getAttribute("sdkType");
        String timestamp = session.getAttribute("timestamp");
        if (StringUtils.isNotBlank(timestamp) && checkTimeInterval(Long.valueOf(timestamp))) {
            result.put("code", 4010);
            result.put("msg", "无效的时间");
            session.sendText(result.toJSONString());
            session.close();
            return;
        }
        if (StringUtils.isNotBlank(screenCode) && sdkType.equals(AuthSignTypeEnum.H5)) {
            ResponseWrap<DeviceMatchVO> matchDeviceByScreen = remoteDeviceApi.getMatchDeviceByScreen(screenCode);
            if (matchDeviceByScreen.getCode() == 200 && matchDeviceByScreen.getData() != null) {
                DeviceMatchVO data = matchDeviceByScreen.getData();
                String deviceMaster = data.getDeviceMaster();
                String deviceSlave = data.getDeviceSlave();
                Session screenSession = sessionComponent.getScreenSession(deviceMaster);
                if (screenSession != null) {
                    log.info("新投屏上线，将旧投屏进行下线处理，master：{}, slave：{}", deviceMaster, deviceSlave);
                    JSONObject oldResult = new JSONObject();
                    oldResult.put("code", 204);
                    oldResult.put("msg", "已在其他地方投屏，当前投屏已下线");
                    screenSession.sendText(oldResult.toJSONString());
                    screenSession.flush();
                    screenSession.close();
//                    sessionComponent.offlineScreen(deviceMaster);
                }
                session.setAttribute("master", deviceMaster);
                session.setAttribute("slave", deviceSlave);
                screenSession = session;
                sessionComponent.setScreenSession(deviceMaster, screenSession);
                result.put("code", 200);
                result.put("msg", "成功");
                session.sendText(result.toJSONString());
                return;
            }
            result.put("code", 404);
            result.put("msg", "投屏码错误, 请输入正确的投屏码!");
            session.sendText(result.toJSONString());
            session.close();
            return;
        }

        String imei = session.getAttribute("imei");
        String sessionId = session.id().asLongText();
        //业务校验
        //连接缓存管理
        sessionComponent.online(imei, session);
        // 如果没有传入sdkType 或者传入的sdkType是device 则完成设备初始化操作
        if (AuthSignTypeEnum.DEVICE.equals(sdkType) && deviceOpenInitComponent.deviceCheck(session, imei)) {
            //记录当前设备号对应sessionId
            redisTemplate.opsForHash().put(RedisPrefixKey.sessionMapKey(), imei, sessionId);
            //标识初始化完成
            deviceOpenInitComponent.putInitStatus(imei, Boolean.TRUE);
        }
    }

    /**
     * 检查时间区间
     *
     * @param time
     * @return
     */
    public boolean checkTimeInterval(long time) {
        long currentTime = System.currentTimeMillis();
        if (((currentTime - time) >= intervalTime) || ((currentTime - time) <= -intervalTime)) {
            return true;
        }
        return false;
    }
}

