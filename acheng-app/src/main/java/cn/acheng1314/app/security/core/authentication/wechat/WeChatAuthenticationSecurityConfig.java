/**
 *
 */
package cn.acheng1314.app.security.core.authentication.wechat;

import cn.acheng1314.app.security.core.authentication.user.details.CodeUserDetailsServiceImpl;
import cn.acheng1314.data.utils.RedisUtil;
import cn.acheng1314.push.feign.RemotePushApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.SecurityConfigurerAdapter;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.DefaultSecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Component;

/**
 * 短信登录配置
 *
 * @author guaniuqaq
 *
 */
@Component
public class WeChatAuthenticationSecurityConfig extends SecurityConfigurerAdapter<DefaultSecurityFilterChain, HttpSecurity> {

    @Autowired
    private AuthenticationSuccessHandler authenticationSuccessHandler;

    @Autowired
    private AuthenticationFailureHandler authenticationFailureHandler;

    @Autowired
    private CodeUserDetailsServiceImpl userDetailsService;

    @Autowired
    private RemotePushApi remotePushApi;

    @Autowired
    private RedisUtil redisUtil;

    @Override
    public void configure(HttpSecurity http) {

        WeChatAuthenticationFilter weChatAuthenticationFilter = new WeChatAuthenticationFilter();
        weChatAuthenticationFilter.setAuthenticationManager(http.getSharedObject(AuthenticationManager.class));
        weChatAuthenticationFilter.setAuthenticationSuccessHandler(authenticationSuccessHandler);
        weChatAuthenticationFilter.setAuthenticationFailureHandler(authenticationFailureHandler);

        WeChatCodeAuthenticationProvider smsCodeAuthenticationProvider = new WeChatCodeAuthenticationProvider();
        smsCodeAuthenticationProvider.setUserDetailsService(userDetailsService);

        http.authenticationProvider(smsCodeAuthenticationProvider)
                .addFilterAfter(weChatAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
    }

}
