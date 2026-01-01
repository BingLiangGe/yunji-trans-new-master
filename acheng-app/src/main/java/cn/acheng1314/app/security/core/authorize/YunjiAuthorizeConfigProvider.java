/**
 *
 */
package cn.acheng1314.app.security.core.authorize;

import cn.acheng1314.app.security.core.properties.SecurityConstants;
import cn.acheng1314.app.security.core.properties.SecurityProperties;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.ExpressionUrlAuthorizationConfigurer;
import org.springframework.stereotype.Component;

/**
 * 核心模块的授权配置提供器，安全模块涉及的url的授权配置在这里。
 *
 * @author guaniuqaq
 *
 */
@Component
@Order(Integer.MIN_VALUE)
public class YunjiAuthorizeConfigProvider implements AuthorizeConfigProvider {

    @Autowired
    private SecurityProperties securityProperties;

    @Override
    public boolean config(ExpressionUrlAuthorizationConfigurer<HttpSecurity>.ExpressionInterceptUrlRegistry config) {
        config.antMatchers(SecurityConstants.SIGN_IN_PROCESSING_URL_PASSWORD,
                SecurityConstants.FLASH_MOBILE_URL,
                SecurityConstants.CHECK_CODE_BY_UPDATE,
                SecurityConstants.DEFAULT_WE_CHAT_URL,
                SecurityConstants.DEFAULT_SIGN_IN_PROCESSING_URL_MOBILE,
                SecurityConstants.CHECK_OPEN_ID_HAS_USER,
                SecurityConstants.DEFAULT_SIGN_IN_PROCESSING_URL_OPENID,
                SecurityConstants.DEFAULT_VALIDATE_CODE_URL_PREFIX,
                SecurityConstants.VALIDATE_CODE_BINDING_URL_PREFIX,
                SecurityConstants.DEFAULT_USER_REGISTER_URL,
                SecurityConstants.FORGET_PASSWORD_SEND_MSG,
                SecurityConstants.FORGET_PASSWORD_CHECK_MSG,
                SecurityConstants.FORGET_PASSWORD_MODIFY,
                SecurityConstants.FAILED_RECORD,
                SecurityConstants.SHARE_URL,
                SecurityConstants.SHARE_DOWNLOAD_URL,
                SecurityConstants.CONVERT_AUDIO_URL,
                "/swagger-ui.html",
                "/swagger-resources/**",
                "/v2/**",
                securityProperties.getBrowser().getSignInPage(),
                securityProperties.getBrowser().getSignUpUrl(),
                securityProperties.getBrowser().getSession().getSessionInvalidUrl()).permitAll();

        if (StringUtils.isNotBlank(securityProperties.getBrowser().getSignOutUrl())) {
            config.antMatchers(securityProperties.getBrowser().getSignOutUrl()).permitAll();
        }
        return false;
    }

}
