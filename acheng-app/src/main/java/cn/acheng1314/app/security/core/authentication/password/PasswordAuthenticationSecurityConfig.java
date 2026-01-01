package cn.acheng1314.app.security.core.authentication.password;

import cn.acheng1314.app.security.core.authentication.flashmobile.FlashMobileAuthenticationFilter;
import cn.acheng1314.app.security.core.authentication.user.details.PasswordUserDetailsServiceImpl;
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
 * 密码认证配置
 * 
 * @author guaniuqaq
 *
 */
@Component
public class PasswordAuthenticationSecurityConfig extends SecurityConfigurerAdapter<DefaultSecurityFilterChain, HttpSecurity> {

	@Autowired
	private AuthenticationSuccessHandler authenticationSuccessHandler;

	@Autowired
	private AuthenticationFailureHandler authenticationFailureHandler;
	
	@Autowired
	private PasswordUserDetailsServiceImpl passwordUserDetailsService;


	@Override
	public void configure(HttpSecurity http){

		PasswordAuthenticationFilter usernamePasswordAuthenticationFilter = new PasswordAuthenticationFilter();
		usernamePasswordAuthenticationFilter.setAuthenticationManager(http.getSharedObject(AuthenticationManager.class));
		usernamePasswordAuthenticationFilter.setAuthenticationSuccessHandler(authenticationSuccessHandler);
		usernamePasswordAuthenticationFilter.setAuthenticationFailureHandler(authenticationFailureHandler);

		PasswordAuthenticationProvider passwordAuthenticationProvider = new PasswordAuthenticationProvider();
		passwordAuthenticationProvider.setUserDetailsService(passwordUserDetailsService);

		http.authenticationProvider(passwordAuthenticationProvider).addFilterAfter(usernamePasswordAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
	}

}
