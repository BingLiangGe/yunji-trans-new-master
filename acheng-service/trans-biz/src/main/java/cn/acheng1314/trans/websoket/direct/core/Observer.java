package cn.acheng1314.trans.websoket.direct.core;


import cn.acheng1314.trans.websoket.direct.core.model.MessageInfo;

public interface Observer {
    void update(MessageInfo msg);
}
