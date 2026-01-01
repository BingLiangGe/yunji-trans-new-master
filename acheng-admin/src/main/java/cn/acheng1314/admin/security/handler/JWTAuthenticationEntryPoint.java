package cn.acheng1314.admin.security.handler;

import acheng1314.cn.model.ResponseWrap;
import com.alibaba.fastjson.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.Serializable;

/**
 * 没有携带token或者token无效
 */

@Component
public class JWTAuthenticationEntryPoint implements AuthenticationEntryPoint, Serializable {
    private static final long serialVersionUID = -1;

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=utf-8");
        response.setStatus(HttpServletResponse.SC_OK);
        ResponseWrap<Object> wrap = ResponseWrap.instance().wrap(HttpStatus.UNAUTHORIZED, authException.getMessage());
        response.getWriter().println(JSONObject.toJSONString(wrap));
        response.getWriter().flush();
    }
}
