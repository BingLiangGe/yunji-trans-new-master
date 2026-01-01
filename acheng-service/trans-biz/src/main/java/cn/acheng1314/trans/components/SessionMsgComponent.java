package cn.acheng1314.trans.components;

import acheng1314.cn.exceptions.*;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.enums.ResponseStatusEnum;
import com.alibaba.fastjson.JSON;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.io.Serializable;

@Component
public class SessionMsgComponent {

    public void fail(Session session, HttpStatus status, String msg) {
        session.sendText(ResponseWrap.instance().initHttpCode(status, msg).toJSONString());
    }

    public void fail(Session session, ResponseStatusEnum statusEnum) {
        session.sendText(ResponseWrap.instance().init(statusEnum.getCode(), statusEnum.getMessage()).toJSONString());
    }

    public void fail(Session session, Exception e) {
        if (e instanceof BusinessException) {
            fail(session, HttpStatus.BAD_REQUEST, e.getMessage());
        } else if (e instanceof NotFoundException) {
            fail(session, HttpStatus.NOT_FOUND, e.getMessage());
        } else if (e instanceof AuthException) {
            fail(session, HttpStatus.UNAUTHORIZED, e.getMessage());
        } else if (e instanceof ForbiddenException) {
            fail(session, HttpStatus.FORBIDDEN, e.getMessage());
        } else if (e instanceof ParamsException) {
            fail(session, HttpStatus.BAD_REQUEST, e.getMessage());
        } else {
            fail(session, HttpStatus.INTERNAL_SERVER_ERROR, "服务繁忙");
        }
    }
}
