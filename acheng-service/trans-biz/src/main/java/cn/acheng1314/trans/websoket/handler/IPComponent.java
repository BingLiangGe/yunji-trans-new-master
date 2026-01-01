package cn.acheng1314.trans.websoket.handler;

import acheng1314.cn.util.RedisKeyFormatUtil;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.cache.BlackListCache;
import cn.acheng1314.trans.entity.TransBlacklist;
import cn.acheng1314.trans.service.ITransBlacklistService;
import io.netty.handler.codec.http.HttpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.net.InetSocketAddress;
import java.util.concurrent.TimeUnit;

@Component
public class IPComponent {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;


    @Autowired
    private ITransBlacklistService transBlacklistService;


    /**
     * 仅在IPV4上面测试过，不知是否可用于IPV6
     * 获取客户端的ip地址
     *
     * @param session
     * @param httpHeaders
     * @return
     */
    public String getClientIp(Session session, HttpHeaders httpHeaders) {
        String ip = httpHeaders.get("x-forwarded-for");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = httpHeaders.get("Proxy-Client-IP");
        }

        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {

            ip = httpHeaders.get("WL-Proxy-Client-IP");

        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            InetSocketAddress insocket = (InetSocketAddress) session.channel().remoteAddress();
            ip = insocket.getAddress().getHostAddress();
        }
        //为什么会有这一步，因为经过多层代理后会有多个代理，取第一个ip地址就可以了
        if (ip.trim().contains(",")) {
            String[] ips = ip.split(",");
            ip = ips[0];
        }
        return ip;
    }

    /**
     * 校验ip地址
     *
     * @param ip
     * @return
     */
    public boolean checkIp(String ip) {
        //先查询数据库中是否存在禁用ip，有则返回false
        TransBlacklist transBlacklist = transBlacklistService.getBlacklistByIp(ip);
        //如果设备已经锁定，则返回false
        if (null != transBlacklist && transBlacklist.getIsLock()) return false;
        //查询数据库中是否存在，不存在创建，加一
        String key = RedisKeyFormatUtil.generateBlackKey(BlackListCache.serviceName, ip);
        Object obj = redisTemplate.opsForValue().get(key);
        Long incr = redisTemplate.opsForValue().increment(key, 1);
        if (null == obj) {
            redisTemplate.expire(key, 60, TimeUnit.SECONDS);
        }
        if (incr != null && incr > 20) {
            if (null == transBlacklist) {
                transBlacklist = new TransBlacklist();
                transBlacklist.setIp(ip);
            }
            transBlacklist.setIsLock(true);
            transBlacklistService.saveOrUpdate(transBlacklist);
            return false;
        }
        return true;
    }

}
