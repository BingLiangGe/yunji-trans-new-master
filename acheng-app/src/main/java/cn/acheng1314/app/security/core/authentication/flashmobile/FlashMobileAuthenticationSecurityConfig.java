package cn.acheng1314.app.security.core.authentication.flashmobile;

import cn.acheng1314.app.security.core.authentication.mobile.SmsCodeAuthenticationFilter;
import cn.acheng1314.app.security.core.authentication.user.details.CodeUserDetailsServiceImpl;
import cn.acheng1314.flashmobile.config.FlashMobileConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.SecurityConfigurerAdapter;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.DefaultSecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

/**
 * 一键登录认证配置
 */
@Component
public class FlashMobileAuthenticationSecurityConfig extends SecurityConfigurerAdapter<DefaultSecurityFilterChain, HttpSecurity> {

    @Autowired
    private AuthenticationSuccessHandler authenticationSuccessHandler;

    @Autowired
    private AuthenticationFailureHandler authenticationFailureHandler;

    @Autowired
    private CodeUserDetailsServiceImpl codeUserDetailsService;

    @Autowired
    private FlashMobileConfig flashMobileConfig;


    @Override
    public void configure(HttpSecurity http) {
        FlashMobileAuthenticationFilter flashMobileAuthenticationFilter = new FlashMobileAuthenticationFilter();
        flashMobileAuthenticationFilter.setAuthenticationManager(http.getSharedObject(AuthenticationManager.class));
        flashMobileAuthenticationFilter.setAuthenticationSuccessHandler(authenticationSuccessHandler);
        flashMobileAuthenticationFilter.setAuthenticationFailureHandler(authenticationFailureHandler);

        FlashMobileAuthenticationProvider flashMobileAuthenticationProvider = new FlashMobileAuthenticationProvider();
        flashMobileAuthenticationProvider.setUserDetailsService(codeUserDetailsService);
        flashMobileAuthenticationProvider.setFlashMobileConfig(flashMobileConfig);
        http.authenticationProvider(flashMobileAuthenticationProvider)
                .addFilterAfter(flashMobileAuthenticationFilter, SmsCodeAuthenticationFilter.class);

    }
}
