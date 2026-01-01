package cn.acheng1314.admin.security.handler;

import acheng1314.cn.model.ResponseWrap;
import com.alibaba.fastjson.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.Serializable;

/**
 * 没有访问权限
 */
@Component
public class JWTAccessDeniedHandler implements AccessDeniedHandler, Serializable {
    private static final long serialVersionUID = -1;

    @Override
    public void handle(HttpServletRequest httpServletRequest, HttpServletResponse response, AccessDeniedException e) throws IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=utf-8");
        response.setStatus(HttpServletResponse.SC_OK);
        ResponseWrap<Object> wrap = ResponseWrap.instance().wrap(HttpStatus.UNAUTHORIZED, e.getMessage());
        response.getWriter().println(JSONObject.toJSONString(wrap));
        response.getWriter().flush();
    }
}
