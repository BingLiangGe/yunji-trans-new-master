package cn.acheng1314.app.security.core.authentication;

import acheng1314.cn.model.ResponseWrap;
import com.alibaba.fastjson.JSONObject;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class DefaultAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, AccessDeniedException e) throws IOException, ServletException {
        //自定义错误信息
        httpServletResponse.setContentType("application/json;charset=utf-8");
        ResponseWrap<Object> wrap = ResponseWrap.instance().wrap(e, e.getMessage());
        httpServletResponse.getWriter().println(JSONObject.toJSONString(wrap));
        httpServletResponse.getWriter().flush();
    }
}
