package cn.acheng1314.app.security.core.authentication.wechat;

import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.RedisKeyFormatUtil;
import acheng1314.cn.util.RequestUtils;
import cn.acheng1314.app.security.core.properties.SecurityConstants;
import cn.acheng1314.data.utils.RedisUtil;
import cn.acheng1314.push.dto.SmsCodeDTO;
import cn.acheng1314.push.feign.RemotePushApi;
import cn.acheng1314.sms.config.PushConstants;
import cn.acheng1314.sms.enums.SMSTypeCodeEnum;
import cn.acheng1314.user.vo.LoginVO;
import com.alibaba.fastjson.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Objects;

/**
 * 微信登录过滤器
 *
 * @author guaniuqaq
 *
 */
public class WeChatAuthenticationFilter extends AbstractAuthenticationProcessingFilter {

    private boolean postOnly = true;

    public WeChatAuthenticationFilter() {
        super(new AntPathRequestMatcher(SecurityConstants.DEFAULT_WE_CHAT_URL, "POST"));
    }

    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
            throws AuthenticationException {
        if (postOnly && !request.getMethod().equals("POST")) {
            throw new AuthenticationServiceException("Authentication method not supported: " + request.getMethod());
        }

        LoginVO loginVO = JSONObject.parseObject(RequestUtils.getParams(request).toJSONString(), LoginVO.class);

        WeChatAuthenticationToken authRequest = new WeChatAuthenticationToken(loginVO);

        setDetails(request, authRequest);

        return this.getAuthenticationManager().authenticate(authRequest);
    }


    protected void setDetails(HttpServletRequest request, WeChatAuthenticationToken authRequest) {
        authRequest.setDetails(authenticationDetailsSource.buildDetails(request));
    }


}
