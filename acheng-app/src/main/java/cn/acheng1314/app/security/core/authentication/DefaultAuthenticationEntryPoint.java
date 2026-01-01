package cn.acheng1314.app.security.core.authentication;

import acheng1314.cn.model.ResponseWrap;
import com.alibaba.fastjson.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class DefaultAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, AuthenticationException e) throws IOException, ServletException {
        //自定义错误信息
        httpServletResponse.setContentType("application/json;charset=utf-8");
        ResponseWrap<Object> wrap = ResponseWrap.instance().wrap(HttpStatus.BAD_REQUEST, e.getMessage());
        if (e instanceof InsufficientAuthenticationException) {
            wrap = ResponseWrap.instance().wrap(HttpStatus.UNAUTHORIZED, e.getMessage());
            wrap.setMsg("token认证失败");
        }
        httpServletResponse.getWriter().println(JSONObject.toJSONString(wrap));
        httpServletResponse.getWriter().flush();
    }
}
