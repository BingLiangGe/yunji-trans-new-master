package cn.acheng1314.trans.websoket.v5.binary;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.websoket.v5.service.IMessageV5Service;
import cn.acheng1314.trans.websoket.direct.impl.WyASRServiceImpl;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class BinaryBusinessRouteService {

    @Autowired
    private BinaryBusinessFactory factory;

    @Autowired
    private WyASRServiceImpl wyASRService;

    /**
     * 客户端发起start或者end请求
     *
     * @param session
     * @param message
     * @param deviceTag
     */
    public void startOrEnd(Session session, String message, ActionEnum action, String deviceTag) {
        String wyToken = session.getAttribute("wyToken");
        if (StringUtils.isNotBlank(wyToken)) {
            wyASRService.startOrEnd(session, message, wyToken);
            return;
        }
        JSONObject jsonObject = JSON.parseObject(message);
        String seq = jsonObject.getString("seq");
        if (StringUtils.isBlank(seq)) {
            session.sendText(JSON.toJSONString(ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "seq不能为空！")));
            return;
        }
        switch (jsonObject.getString("flag")) {
            case IMessageV5Service.startFlag: {
                factory.getService(action).start(session, jsonObject.toJSONString(), deviceTag);
                break;
            }
            case IMessageV5Service.endFlag: {
                factory.getService(action).end(seq);
                break;
            }
        }
    }

    /**
     * 客户端发起doing请求
     *
     * @param session
     * @param bytes
     */
    public void doing(Session session, String seq, ActionEnum action, byte[] bytes) {
        String wyToken = session.getAttribute("wyToken");
        if (StringUtils.isNotBlank(wyToken)) {
            wyASRService.doing(seq, bytes);
            return;
        }
        factory.getService(action).doing(seq, bytes);
    }
}
