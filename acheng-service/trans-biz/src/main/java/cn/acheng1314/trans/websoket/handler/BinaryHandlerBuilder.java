package cn.acheng1314.trans.websoket.handler;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.components.BinaryCoder;
import cn.acheng1314.trans.components.BinaryDecoderModel;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.ats.service.WangYouAsrRouteService;
import cn.acheng1314.trans.websoket.direct.component.DirectRoutComponent;
import cn.acheng1314.trans.websoket.v5.binary.BinaryBusinessRouteService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class BinaryHandlerBuilder {

    @Autowired
    private BinaryCoder binaryCoder;

    @Autowired
    private BinaryBusinessRouteService binaryBusinessRouteService;

    @Autowired
    private WangYouAsrRouteService wangYouAsrRouteService;

    @Autowired
    private DirectRoutComponent directRoutComponent;

    public void invoke(Session session, byte[] bytes) {
        if (Boolean.TRUE.equals(Boolean.parseBoolean(session.getAttribute("binary")))) {
            BinaryDecoderModel decode;
            ActionEnum action;
            try {
                decode = binaryCoder.decode(bytes);
                action = getAction(decode.getAction());
                if (null == action) {
                    log.error("数据包错误，不存在的指令:{}", decode.getAction());
                    session.sendText(JSON.toJSONString(ResponseWrap.<Void>instance().initHttpCode(HttpStatus.FORBIDDEN, "数据格式错误，请检查发送的二进制报文格式")));
                    return;
                }
            } catch (Exception e) {
                log.error("数据包错误，无法解析数据包！");
                session.sendText(JSON.toJSONString(ResponseWrap.<Void>instance().initHttpCode(HttpStatus.FORBIDDEN, "数据格式错误，请检查发送的二进制报文格式")));
                return;
            }
//            if (ActionEnum.ats.equals(action) && "direct".equalsIgnoreCase(session.getAttribute("mode"))) {
//                directRoutComponent.doing(session.id().asLongText(), decode.getBody());
//                return;
//            }
            binaryBusinessRouteService.doing(session, decode.getSeq(), action, decode.getBody());
        }
    }

    private ActionEnum getAction(byte actionCode) {
        switch (actionCode) {
            case 1:
                return ActionEnum.asr;
            case 2:
                return ActionEnum.at;
            case 3:
                return ActionEnum.ats;
            case 4:
                return ActionEnum.rasr;
        }
        return null;
    }
}
