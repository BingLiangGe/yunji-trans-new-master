package cn.acheng1314.app.security.core.authentication.flashmobile;

import acheng1314.cn.util.RequestUtils;
import cn.acheng1314.app.security.core.properties.SecurityConstants;
import cn.acheng1314.user.vo.LoginVO;
import com.alibaba.fastjson.JSONObject;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class FlashMobileAuthenticationFilter extends AbstractAuthenticationProcessingFilter {

    private boolean postOnly = true;

    public FlashMobileAuthenticationFilter() {
        super(new AntPathRequestMatcher(SecurityConstants.FLASH_MOBILE_URL, "POST"));
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response) throws AuthenticationException {
        if (postOnly && !request.getMethod().equals("POST")) {
            throw new AuthenticationServiceException("Authentication method not supported: " + request.getMethod());
        }

        LoginVO loginVO = getLoginVO(request);

        if (loginVO == null) {
            throw new AuthenticationServiceException("params not found");
        }

        FlashMobileAuthenticationToken authRequest = new FlashMobileAuthenticationToken(loginVO);

        // Allow subclasses to set the "details"
        setDetails(request, authRequest);

        return this.getAuthenticationManager().authenticate(authRequest);
    }

    /**
     * 获取token
     */
    protected LoginVO getLoginVO(HttpServletRequest request){
        return JSONObject.parseObject(RequestUtils.getParams(request).toJSONString(), LoginVO.class);
    }

    protected void setDetails(HttpServletRequest request, FlashMobileAuthenticationToken authRequest) {
        authRequest.setDetails(authenticationDetailsSource.buildDetails(request));
    }

    public void setPostOnly(boolean postOnly) {
        this.postOnly = postOnly;
    }
}
