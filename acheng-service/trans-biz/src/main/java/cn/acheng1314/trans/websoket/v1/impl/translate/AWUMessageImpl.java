package cn.acheng1314.trans.websoket.v1.impl.translate;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.dto.ControlDTO;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.websoket.v1.IMessageV1Service;
import com.alibaba.fastjson.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class AWUMessageImpl implements IMessageV1Service {

    @Override
    public void processMessage(Session session, ControlDTO message, WsMessageBindDTO bindDTO) {
        message.setCode(HttpStatus.OK.value());
        message.setMethod("response");
        session.sendText(JSONObject.toJSONString(message));
    }
}
