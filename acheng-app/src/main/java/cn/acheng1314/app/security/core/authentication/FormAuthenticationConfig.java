/**
 * 
 */
package cn.acheng1314.app.security.core.authentication;

import cn.acheng1314.app.security.core.properties.SecurityConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

/**
 * 表单登录配置
 * 
 * @author guaniuqaq
 */
@Component
public class FormAuthenticationConfig {

	@Autowired
	protected AuthenticationSuccessHandler authenticationSuccessHandler;
	
	@Autowired
	protected AuthenticationFailureHandler authenticationFailureHandler;
	
//	public void configure(HttpSecurity http) throws Exception {
//		http.formLogin()
//				.loginPage(SecurityConstants.DEFAULT_UNAUTHENTICATION_URL)
//				.loginProcessingUrl(SecurityConstants.SIGN_IN_PROCESSING_URL_PASSWORD)
//				.successHandler(authenticationSuccessHandler)
//				.failureHandler(authenticationFailureHandler);
//	}
	
}
