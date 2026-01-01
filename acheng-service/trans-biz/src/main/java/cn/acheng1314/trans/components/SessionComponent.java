package cn.acheng1314.trans.components;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.CloudManagerMatchUserDTO;
import cn.acheng1314.device.feign.RemoteCloudManagerDeviceApi;
import cn.acheng1314.im.enums.ImClientTypeEnum;
import cn.acheng1314.im.feign.RemoteUserOnlineApi;
import cn.acheng1314.netty.pojo.Session;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * session管理
 */
@Slf4j
@Component
public class SessionComponent {

    /**
     * 全局session
     * K,<K,V>格式
     * deviceTag, <clientType, sessionId>
     * 设备号, <上线客户端类型，上线客户端与服务器的连接唯一标识>
     */
    private final ConcurrentHashMap<String, ConcurrentHashMap<String, String>> deviceTagBindClientSessionMap = new ConcurrentHashMap<>();

    /**
     * 用户id与deviceTag的关系绑定map
     * <userId,deviceTag>
     */
    private final ConcurrentHashMap<String, String> userIdBindDeviceTagMap = new ConcurrentHashMap<>();


    @Autowired
    private RemoteCloudManagerDeviceApi remoteCloudManagerDeviceApi;

    @Autowired
    private RemoteUserOnlineApi remoteUserOnlineApi;

    @Autowired
    private INettySessionService nettySessionService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    /**
     * 通过userId获得deviceTag
     *
     * @return
     */
    public String getDeviceTagByUserId(String userId) {
        return userIdBindDeviceTagMap.get(userId);
    }

    /**
     * 获取所有的session
     *
     * @return
     */
    public Map<String, Session> getAllSession() {
        return nettySessionService.getAllSession();
    }

    /**
     * 获取所有投屏session
     * @return
     */
    public Map<String, Session> getScreenAllSession(){
        return nettySessionService.getAllScreenSession();
    }

    /**
     * 上线客户端
     *
     * @param imei    设备号
     * @param session 客户端管道
     */
    public void online(String imei, Session session) {
        String clientType = session.getAttribute("clientType");
        putSessionId(imei, clientType, nettySessionService.addSessionToGroup(session));
        // 异步通知IM项目用户上线
//        ResponseWrap<CloudManagerMatchUserDTO> user = remoteCloudManagerDeviceApi.getByDevice(imei);
//        if (HttpStatus.OK.value() == user.getCode()) {
//            String userId = user.getData().getUserId();
//            if (StringUtils.isNotBlank(userId)) {
//                userIdBindDeviceTagMap.put(userId, imei);
//                remoteUserOnlineApi.online(userId, clientType);
//            }
//        }
    }

    /**
     * 下线客户端
     *
     * @param imei  设备号
     * @param clientType 客户端标识
     */
    public void offline(String imei, String clientType, String sessionId) {
        removeSessionId(imei, clientType, sessionId);
        // 异步通知IM项目用户下线
        ResponseWrap<CloudManagerMatchUserDTO> user = remoteCloudManagerDeviceApi.getByDevice(imei);
        if (HttpStatus.OK.value() == user.getCode()) {
            String userId = user.getData().getUserId();
            if (StringUtils.isNotBlank(userId)) {
                userIdBindDeviceTagMap.remove(userId);
//                remoteUserOnlineApi.offline(userId, clientType);
            }
        }
    }

    /**
     * 下线投屏客户端
     *
     * @param masterDevice
     */
    public void offlineScreen(String masterDevice) {
        nettySessionService.removeScreenSession(masterDevice);
    }

    /**
     * 通过sessionId
     *
     * @param sessionId session唯一标识
     */
    public Session getSession(String sessionId) {
        return nettySessionService.getSessionFromGroup(sessionId);
    }

    /**
     * 获取用户指定的上线客户端连接管道Id
     *
     * @param imei       手机号/设备号
     * @param clientType 上线客户端类型 {@link ImClientTypeEnum}
     */
    public Session getSession(String imei, String clientType) {
        ConcurrentHashMap<String, String> userOnlineClients = deviceTagBindClientSessionMap.get(imei);
        if (null == userOnlineClients) return null;
        String sessionId = userOnlineClients.get(ImClientTypeEnum.getClientTypeParentEnum(clientType).name());
        return getSession(sessionId);
    }

    public void setScreenSession(String deviceImei, Session session) {
        nettySessionService.addSession(deviceImei, session);
    }

    public Session getScreenSession(String deviceImei) {
        return nettySessionService.getScreenByImei(deviceImei);
    }

    /**
     * 获取用户所有的上线客户端连接管道Id
     *
     * @param deviceTag 手机号/设备号
     */
    public Collection<Session> getSessionList(String deviceTag) {
        if(log.isDebugEnabled()) {
            log.debug("获取设备在线列表, 设备号：{}", deviceTag);
            log.debug("当前在线客户端信息：{}", deviceTagBindClientSessionMap.keySet().stream().collect(Collectors.toList()));
        }
        ConcurrentHashMap<String, String> userOnlineClients = deviceTagBindClientSessionMap.get(deviceTag);
        if (null == userOnlineClients) return null;
        return userOnlineClients.values().stream().map(this::getSession).collect(Collectors.toList());
    }

    /**
     * 排除掉指定的客户端后，获取用户所有的上线客户端连接管道Id
     *
     * @param imei       手机号设备号
     * @param clientType 需要排除掉的客户端类型 {@link ImClientTypeEnum}
     */
    public Collection<Session> getSessionList(String imei, String clientType) {
        ConcurrentHashMap<String, String> userOnlineClients = deviceTagBindClientSessionMap.get(imei);
        if (null == userOnlineClients) return null;
        HashMap<String, String> tmpMap = new HashMap<>(userOnlineClients);
        tmpMap.remove(ImClientTypeEnum.getClientTypeParentEnum(clientType).name());
        return tmpMap.values().stream().map(this::getSession).collect(Collectors.toList());
    }

    /**
     * 保存用户上线客户端连接管道
     *
     * @param imei       手机号/设备号
     * @param clientType 客户端标识 {@link ImClientTypeEnum}
     * @param sessionId  服务端与客户端的连接管道Id
     */
    private void putSessionId(String imei, String clientType, String sessionId) {
        ConcurrentHashMap<String, String> userOnlineClients = deviceTagBindClientSessionMap.get(imei);
        if (null == userOnlineClients) userOnlineClients = new ConcurrentHashMap<>();
        ImClientTypeEnum.ImClientParentTypeEnum clientTypeParentEnum = ImClientTypeEnum.getClientTypeParentEnum(clientType);
        userOnlineClients.put(clientTypeParentEnum.name(), sessionId);
        deviceTagBindClientSessionMap.put(imei, userOnlineClients);
    }

    /**
     * 移除用户上线客户端连接管道Id
     *
     * @param imei       手机号/设备号
     * @param clientType 下线客户端类型  {@link ImClientTypeEnum}
     */
    private void removeSessionId(String imei, String clientType, String sessionId) {
        ConcurrentHashMap<String, String> userOnlineClients = deviceTagBindClientSessionMap.get(imei);
        String name = ImClientTypeEnum.getClientTypeParentEnum(clientType).name();
        //如果下线的sessionId还存在于缓存当中，则移除该sessionId
        if (StringUtils.isNotBlank(sessionId) && sessionId.equals(userOnlineClients.get(name))) {
            userOnlineClients.remove(name);
        }
    }

    public String getTsContent(String seq) {
        return nettySessionService.getAndRemoveTsContent(seq);
    }


}
