package cn.acheng1314.admin.security.handler;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.admin.security.constant.AdminConstants;
import cn.acheng1314.admin.security.entity.JwtUser;
import cn.acheng1314.admin.security.utils.SysLogUtils;
import cn.acheng1314.data.utils.RedisUtil;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @description: 登出成功
 */
@Component
public class JWTLogoutSuccessHandler implements LogoutSuccessHandler {
    @Autowired
    private RedisUtil redisUtil;

    @Override
    public void onLogoutSuccess(HttpServletRequest httpServletRequest, HttpServletResponse response, Authentication authentication)
            throws IOException, ServletException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=utf-8");
        response.setStatus(HttpServletResponse.SC_OK);
        if(null != authentication) {
            JwtUser jwtUser = (JwtUser) authentication.getPrincipal();
            SysLogUtils.clearContext();
            redisUtil.del(AdminConstants.PROJECT_PREFIX + AdminConstants.OAUTH_PREFIX + jwtUser.getUsername());
        }
        ResponseWrap<Object> wrap = ResponseWrap.instance().initHttpCode(HttpStatus.OK,"登出成功");
        response.getWriter().println(JSONObject.toJSONString(wrap));
        response.getWriter().flush();
    }
}