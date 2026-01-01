package cn.acheng1314.trans.websoket.handler;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.im.enums.ImClientTypeEnum;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.rabbitmq.config.RabbitProducer;
import cn.acheng1314.rabbitmq.constants.RabbitConstants;
import cn.acheng1314.trans.components.INettySessionService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Map;


/**
 * 分布式多客户端Session链接唯一管理
 */
@Component
public class UniqueSessionComponent {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private RabbitProducer rabbitProducer;

    @Autowired
    private INettySessionService nettySessionService;

    /**
     * 记录clientType-deviceTag与sessionId的键值对hashMap
     */
    private static final String SESSION_ID_MAP = "UNIQUE_SESSION:SESSION_ID_MAP";

    /**
     * deviceTag的上线端点记录文件夹
     */
    private static final String SESSION_CLIENT_TYPE_SET = "UNIQUE_SESSION:SESSION_CLIENT_TYPE_MAP:";

    private String uniqueKey(String prefix, String key) {
        return String.format("%s-%s", prefix, key);
    }

    /**
     * session唯一检查
     * 如果session唯一则返回true
     *
     * @return
     */
    public void uniqueCheck(Session session) {
        //设备号
        String imei = session.getAttribute("imei");

        //客户端类型
        String clientType = session.getAttribute("clientType");

        //如果不传入clientType，默认给一个类型前缀，区分正常客户端
        if (StringUtils.isBlank(clientType)) {
            clientType = ImClientTypeEnum.XX.name();
            session.setAttribute("clientType", clientType);
        }

        // 将客户端类型归档为大类型
        String parentClientType = ImClientTypeEnum.getClientTypeParentEnum(clientType).name();

        //redisMapItemKey
        String uniqueKey = uniqueKey(parentClientType, imei);
        String typesKey = String.format("%s%s", UniqueSessionComponent.SESSION_CLIENT_TYPE_SET, imei);

        //查询用户客户端类型与设备号记录的sessionId
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(typesKey);
        String clientTypeFinal = clientType;
        // 如果已经存在登录对应客户端的用户，将老链接踢出,通知对应session存储的服务器，踢出该session
        if (entries.values().stream().anyMatch(parentType -> parentClientType.equals(parentType.toString()))) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("sessionId", redisTemplate.opsForHash().get(SESSION_ID_MAP, uniqueKey));
            jsonObject.put("imei", imei);
            jsonObject.put("parentClientType", parentClientType);
            jsonObject.put("clientType", clientTypeFinal);
//            rabbitProducer.sendMQMessageAtOnce(jsonObject.toJSONString(), RabbitConstants.TRANS_UNIQUE_SESSION_EXCHANGE, RabbitConstants.TRANS_UNIQUE_SESSION_ROUTE_KEY);
            close(jsonObject.toJSONString());
        }
        // 更新记录为当前链接信息
        redisTemplate.opsForHash().put(SESSION_ID_MAP, uniqueKey, session.id().asLongText());

        //记录登录的客户端类型列表
        redisTemplate.opsForHash().put(typesKey, clientType, parentClientType);
    }

    /**
     * 退出连接，清理记录
     *
     * @param imei       手机号/设备号
     * @param clientType 客户端标记
     */
    public void close(String imei, String clientType) {
        //删除客户端类型列表中的当前下线客户端
        redisTemplate.opsForHash().delete(String.format("%s%s", UniqueSessionComponent.SESSION_CLIENT_TYPE_SET, imei), clientType);
    }

    /**
     * 移除session
     *
     * @param jsonBody mq发送过来的需要踢出的session标记信息
     */
    private void close(String jsonBody) {
        JSONObject jsonObject = JSON.parseObject(jsonBody);
        String sessionId = jsonObject.getString("sessionId"); // sessionId标记
        String imei = jsonObject.getString("imei"); // 设备号
        String clientType = jsonObject.getString("clientType"); // 登录的客户端标识
        String parentClientType = jsonObject.getString("parentClientType"); // 登录的大端
        Session session = nettySessionService.getSessionFromGroup(sessionId);
        // 如果session不等于空
        // 并且当前的设备号与需要被踢出的设备号一致
        // 并且客户端 PC MOBILE DEVICE 大端一致
        if (null != session
                && imei.equals(session.getAttribute("imei"))
                && ImClientTypeEnum.getClientTypeParentEnum(session.getAttribute("clientType")).name().equals(parentClientType)) {
            session.sendText(ResponseWrap.<Void>instance()
                    .initHttpCode(HttpStatus.CONFLICT, String.format("您的账号在%s客户端上线，如非本人操作，请联系客服。", clientType))
                    .toJSONString()
            );
            session.flush();
            session.close();
        }
    }
}
