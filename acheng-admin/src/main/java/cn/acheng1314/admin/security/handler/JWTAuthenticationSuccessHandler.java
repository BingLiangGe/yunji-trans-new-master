package cn.acheng1314.admin.security.handler;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.admin.security.constant.AdminConstants;
import cn.acheng1314.admin.security.entity.JwtResponse;
import cn.acheng1314.admin.security.entity.JwtUser;
import cn.acheng1314.admin.security.utils.JwtTokenUtils;
import cn.acheng1314.data.utils.RedisUtil;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * 用户登录成功时返回给前端的数据
 */
@Component
public class JWTAuthenticationSuccessHandler implements AuthenticationSuccessHandler {
    @Autowired
    private RedisUtil redisUtil;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest httpServletRequest, HttpServletResponse response, Authentication authentication)
            throws IOException, ServletException {
        JwtUser userDetails = (JwtUser) authentication.getPrincipal();
        String jwtToken = JwtTokenUtils.createToken(userDetails.getUsername(), "ADMIN", true);
        redisUtil.set(AdminConstants.PROJECT_PREFIX + AdminConstants.OAUTH_PREFIX + userDetails.getUsername(), jwtToken,
                AdminConstants.JWT_TTL, TimeUnit.MILLISECONDS);

        JwtResponse jwtResponse = new JwtResponse(jwtToken, userDetails.getUsername(), userDetails.getId(), AdminConstants.JWT_TTL);
        response(jwtResponse, response);
    }

    private void response(JwtResponse jwtResponse, HttpServletResponse response) throws IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=utf-8");
        response.setStatus(HttpServletResponse.SC_OK);
        ResponseWrap<JwtResponse> wrap = ResponseWrap.<JwtResponse>instance().wrap(jwtResponse, "登录成功");
        response.getWriter().println(JSONObject.toJSONString(wrap));
        response.getWriter().flush();
    }
}