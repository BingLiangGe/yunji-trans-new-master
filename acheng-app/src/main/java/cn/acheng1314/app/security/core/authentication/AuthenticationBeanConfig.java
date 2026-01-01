package cn.acheng1314.app.security.core.authentication;

import cn.acheng1314.app.security.core.authentication.user.details.CodeUserDetailsServiceImpl;
import cn.acheng1314.app.security.core.authentication.user.details.PasswordUserDetailsServiceImpl;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.social.security.SocialUserDetailsService;

/**
 * 
 * 认证相关的扩展点配置。配置在这里的bean，业务系统都可以通过声明同类型或同名的bean来覆盖安全
 * 模块默认的配置。
 * 
 * @author guaniuqaq
 *
 */
@Configuration
public class AuthenticationBeanConfig extends WebSecurityConfigurerAdapter {

	/**
	 * 解决AuthenticationManager无法注入问题
	 * @return
	 * @throws Exception
	 */
	@Bean
	@Override
	public AuthenticationManager authenticationManagerBean() throws Exception {
		return super.authenticationManagerBean();
	}

	/**
	 * 验证码登陆
	 * 
	 * @return
	 */
	@Bean
	@ConditionalOnMissingBean(CodeUserDetailsServiceImpl.class)
	public UserDetailsService codeUserDetailsService() {
		return new CodeUserDetailsServiceImpl();
	}

	/**
	 * 微信登陆认证器
	 * 
	 * @return
	 */
	@Bean
	@ConditionalOnMissingBean(SocialUserDetailsService.class)
	public SocialUserDetailsService socialUserDetailsService() {
		return new CodeUserDetailsServiceImpl();
	}

	/**
	 * 密码登陆认证器
	 * @return
	 */
	@Bean
	@ConditionalOnMissingBean(PasswordUserDetailsServiceImpl.class)
	public UserDetailsService passwordUserDetailsService(){
		return new PasswordUserDetailsServiceImpl();
	}

}
