package cn.acheng1314.admin.security.config;

import cn.acheng1314.admin.security.filter.JwtRequestFilter;
import cn.acheng1314.admin.security.handler.*;
import cn.acheng1314.admin.security.service.impl.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.ServletListenerRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import org.springframework.web.cors.CorsUtils;

import javax.servlet.http.HttpSession;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 *
 */
@Configuration
public class WebSecurityConfig extends WebSecurityConfigurerAdapter {

    /**
     * 未登陆时返回 JSON 格式的数据给前端（否则为 html）
     */
    @Autowired
    private JWTAuthenticationEntryPoint authenticationEntryPoint;

    /**
     * 登录成功返回的 JSON 格式数据给前端（否则为 html）
     */
    @Autowired
    private JWTAuthenticationSuccessHandler authenticationSuccessHandler;

    /**
     * 登录失败返回的 JSON 格式数据给前端（否则为 html）
     */
    @Autowired
    private JWTAuthenticationFailureHandler authenticationFailureHandler;


    /**
     * 注销成功返回的 JSON 格式数据给前端（否则为 登录时的 html）
     */
    @Autowired
    private JWTLogoutSuccessHandler logoutSuccessHandler;

    /**
     * 无权访问返回的 JSON 格式数据给前端（否则为 403 html 页面）
     */
    @Autowired
    private JWTAccessDeniedHandler accessDeniedHandler;

    /**
     * 自定义user
     */
    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    /**
     * JWT 拦截器
     */
    @Autowired
    private JwtRequestFilter jwtAuthenticationTokenFilter;

    @Autowired
    private YunJiPasswordEncoder yunJiPasswordEncoder;

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        // 加入自定义的安全认证
        auth.userDetailsService(userDetailsService).passwordEncoder(yunJiPasswordEncoder);
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        // 去掉 CSRF
        http.csrf().disable()
//                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS) // 关闭token
//                .and()
                .httpBasic().authenticationEntryPoint(authenticationEntryPoint)
                .and()
                //定义哪些URL需要被保护、哪些不需要被保护
                .authorizeRequests()
                .requestMatchers(CorsUtils::isPreFlightRequest)
                .permitAll()
                .antMatchers(
                        "/favicon.ico",
                        "/actuator/**",
                        "/swagger-ui.html",
                        "/swagger-resources/**",
                        "/webjars/**",
                        "/v2/**").permitAll()
                .anyRequest().authenticated()
//                .anyRequest().access("@authService.hasPermission(request,authentication)")
//                .anyRequest()//任何请求,登录后可以访问
//                .access("@rbacauthorityservice.hasPermission(request,authentication)") // RBAC 动态 url 认证
                .and()
                //开启登录, 定义当需要用户登录时候，转到的登录页面
                .formLogin()
//                .loginPage("/test/login.html")
                .loginProcessingUrl("/authentication/password")
                // 登录成功
                .successHandler(authenticationSuccessHandler)
                // 登录失败
                .failureHandler(authenticationFailureHandler)
                .permitAll()
                .and()
                .logout()//默认注销行为为logout
                .logoutUrl("/authentication/logout")
                .logoutSuccessHandler(logoutSuccessHandler)
                .permitAll();
        // 记住我
//        http.rememberMe().rememberMeParameter("remember-me")
//                .userDetailsService(userDetailsService).tokenValiditySeconds(1000);
        // 无权访问 JSON 格式的数据
        http.exceptionHandling().accessDeniedHandler(accessDeniedHandler);
        // JWT Filter
        http.addFilterBefore(jwtAuthenticationTokenFilter, UsernamePasswordAuthenticationFilter.class);
    }


    /**
     * 注册Servlet Listener,用于发布Session的创建和销毁事件
     */
    @Bean
    public ServletListenerRegistrationBean httpSessionEventPublisher() {
        ServletListenerRegistrationBean<HttpSessionEventPublisher> registration = new ServletListenerRegistrationBean<>();
        registration.setListener(new HttpSessionEventPublisher());
        return registration;
    }

    @Bean(name = "onlineUser")
    public Map<String, HttpSession> onlineUser() {
        return new ConcurrentHashMap<>();
    }

}