package cn.acheng1314.trans.websoket.v5.binary;

import cn.acheng1314.netty.pojo.Session;

public interface IDoingBinaryBusinessService {

    void start(Session session, String message, String deviceTag);

    void doing(String seq, byte[] bytes);

    void end(String seq);

}
