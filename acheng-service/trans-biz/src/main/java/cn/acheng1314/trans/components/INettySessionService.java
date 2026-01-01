package cn.acheng1314.trans.components;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * ws-netty的相关session管理工作，支持并发，高并发场景下可能部分操作tag操作失败
 *
 * @author cheng
 */
public interface INettySessionService {

    Map<String, Session> getAllSession();

    Map<String, Session> getAllScreenSession();

    /**
     * 用于投屏使用 TS 返回源语言
     * @param seq
     * @param content
     */
    void putTsContent(String seq,String content);

    /**
     * 获取并删除 TS 源语言数据
     * @param seq
     * @return
     */
    String getAndRemoveTsContent(String seq);

    /**
     * 添加session到group管理
     *
     * @param session
     * @return
     */
    String addSessionToGroup(Session session);

    /**
     * 添加操作tag和session绑定
     *
     * @param sessionTag
     * @param opTag
     * @return
     */
    boolean addSessionOpTag(String sessionTag, String opTag);

    /**
     * 通过唯一标识获取session
     *
     * @param tag
     * @return
     */
    Session getSessionFromGroup(String tag);

    /**
     * 通过操作tag从session库中获取session
     *
     * @param opTag
     * @return
     */
    Session getSessionFromGroupByOpTag(String opTag);

    /**
     * 通过唯一标识移除session
     *
     * @param tag
     */
    void removeSession(String tag);

    /**
     * 通过投屏码将session 设置到缓存中
     *
     * @param deviceImei
     */
    void addSession(String deviceImei, Session session);

    /**
     * 获取投屏 Session
     * @param deviceImei
     * @return
     */
    Session getScreenByImei(String deviceImei);


    void removeScreenSession(String tag);

    /**
     * 移除操作标记
     *
     * @param opTag
     */
    void removeOpTag(String opTag);

    /**
     * 通过操作token移除session缓存
     *
     * @param opTag
     */
    void removeSessionByOpTag(String opTag);


}
