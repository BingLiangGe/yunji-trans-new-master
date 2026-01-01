/**
 *
 */
package cn.acheng1314.app.security.server;

import cn.acheng1314.app.security.core.authentication.*;
import cn.acheng1314.app.security.core.authentication.flashmobile.FlashMobileAuthenticationSecurityConfig;
import cn.acheng1314.app.security.core.authentication.password.PasswordAuthenticationSecurityConfig;
import cn.acheng1314.app.security.core.authentication.mobile.SmsCodeAuthenticationSecurityConfig;
import cn.acheng1314.app.security.core.authentication.wechat.WeChatAuthenticationSecurityConfig;
import cn.acheng1314.app.security.core.authorize.AuthorizeConfigManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.config.annotation.web.configuration.EnableResourceServer;
import org.springframework.security.oauth2.config.annotation.web.configuration.ResourceServerConfigurerAdapter;
import org.springframework.security.oauth2.config.annotation.web.configurers.ResourceServerSecurityConfigurer;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

/**
 * 资源服务器配置
 *
 * @author guaniuqaq
 *
 */
@Configuration
@EnableResourceServer
public class YunJiResourceServerConfig extends ResourceServerConfigurerAdapter {

	@Autowired
	protected AuthenticationSuccessHandler defaultAuthenticationSuccessHandler;

	@Autowired
	protected AuthenticationFailureHandler defaultAuthenticationFailureHandler;

	@Autowired
	private SmsCodeAuthenticationSecurityConfig smsCodeAuthenticationSecurityConfig;

	@Autowired
	private PasswordAuthenticationSecurityConfig passwordAuthenticationSecurityConfig;

	@Autowired
	private FlashMobileAuthenticationSecurityConfig flashMobileAuthenticationSecurityConfig;

	@Autowired
	private AuthorizeConfigManager authorizeConfigManager;

	@Autowired
	private LogoutAuthenticationConfig logoutAuthenticationConfig;

	@Autowired
	private DefaultAccessDeniedHandler defaultAccessDeniedHandler;

	@Autowired
	private DefaultAuthenticationEntryPoint defaultAuthenticationEntryPoint;

	@Autowired
	private WeChatAuthenticationSecurityConfig weChatAuthenticationSecurityConfig;

	@Override
	public void configure(HttpSecurity http) throws Exception {

		logoutAuthenticationConfig.configure(http);
		http
            .apply(smsCodeAuthenticationSecurityConfig)
				.and()
			.apply(passwordAuthenticationSecurityConfig)
				.and()
			.apply(flashMobileAuthenticationSecurityConfig)
				.and()
            .apply(weChatAuthenticationSecurityConfig)
				.and()
			.exceptionHandling()
				.accessDeniedHandler(defaultAccessDeniedHandler)
				.authenticationEntryPoint(defaultAuthenticationEntryPoint)
				.and()
			.csrf().disable();

		authorizeConfigManager.config(http.authorizeRequests());
	}

	@Override
	public void configure(ResourceServerSecurityConfigurer resources) {
		resources.authenticationEntryPoint(defaultAuthenticationEntryPoint)
				.accessDeniedHandler(defaultAccessDeniedHandler);
	}

}