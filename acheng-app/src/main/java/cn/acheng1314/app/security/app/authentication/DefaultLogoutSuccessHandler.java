package cn.acheng1314.app.security.app.authentication;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.app.constants.AppConstants;
import cn.acheng1314.data.utils.RedisUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.provider.OAuth2Authentication;
import org.springframework.security.oauth2.provider.token.ConsumerTokenServices;
import org.springframework.security.oauth2.provider.token.TokenStore;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @description: 登出成功
 */
@Slf4j
@Component
public class DefaultLogoutSuccessHandler implements LogoutSuccessHandler {
    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private ConsumerTokenServices consumerTokenServices;

    @Autowired
    private TokenStore tokenStore;

    @Override
    public void onLogoutSuccess(HttpServletRequest httpServletRequest, HttpServletResponse response, Authentication authentication)
            throws IOException, ServletException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=utf-8");
        response.setStatus(HttpServletResponse.SC_OK);
        String token = httpServletRequest.getHeader("Authorization");
        try {
            if (StringUtils.isNotBlank(token)) {
                token = token.replace("Bearer", "").trim();
                OAuth2Authentication oAuth2Authentication = tokenStore.readAuthentication(token);
                redisUtil.del(AppConstants.APP_REDIS_GLOBAL_PREFIX + AppConstants.USER_NAME_TOKEN_PREFIX + oAuth2Authentication.getDetails() + oAuth2Authentication.getName());
                consumerTokenServices.revokeToken(token);
                SecurityContextHolder.clearContext();
            }
        } catch (Exception e) {
            log.info("登出出现异常:", e);
        }
        ResponseWrap<Object> wrap = ResponseWrap.instance().initHttpCode(HttpStatus.OK, "登出成功");
        response.getWriter().println(JSONObject.toJSONString(wrap));
        response.getWriter().flush();
    }
}