package com.farsunset.lvxin.config;

import com.farsunset.lvxin.mvc.interceptor.AppUploadInterceptor;
import com.farsunset.lvxin.mvc.interceptor.DashboardUploadInterceptor;
import com.farsunset.lvxin.mvc.interceptor.SessionInterceptor;
import com.farsunset.lvxin.mvc.interceptor.TokenInterceptor;
import com.farsunset.lvxin.mvc.resolver.PageArgumentResolver;
import com.farsunset.lvxin.mvc.resolver.TokenArgumentResolver;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.server.ErrorPage;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.servlet.server.ConfigurableServletWebServerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.util.unit.DataSize;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;
import java.util.List;

@Configuration
public class MVCConfig implements WebMvcConfigurer, WebServerFactoryCustomizer<ConfigurableServletWebServerFactory> {


    @Value("${sys.dashboard.template.multipart.max-file-size}")
    private DataSize templateFileMaxSize;

    @Value("${sys.dashboard.logo.multipart.max-file-size}")
    private DataSize logoFileMaxSize;

    @Resource
    private TokenInterceptor tokenInterceptor;

    @Resource
    private SessionInterceptor sessionInterceptor;

    @Resource
    private AppUploadInterceptor appUploadInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(tokenInterceptor).addPathPatterns("/api/**")
                .excludePathPatterns("/api/user/login", "/api/user/loginSms", "/api/user/add", "/api/user/pushSms", "/api/user/validSms", "/api/user/resetPwd", "/api/user/smsAdd", "/api/message/dispatch");

        registry.addInterceptor(sessionInterceptor).addPathPatterns("/dashboard/**")
                .excludePathPatterns("/dashboard/login", "/dashboard/microserver/push");

        DashboardUploadInterceptor templateUploadInterceptor = new DashboardUploadInterceptor(templateFileMaxSize);
        DashboardUploadInterceptor logoUploadInterceptor = new DashboardUploadInterceptor(logoFileMaxSize);

        registry.addInterceptor(appUploadInterceptor).addPathPatterns("/api/file/upload");
        registry.addInterceptor(templateUploadInterceptor).addPathPatterns("/dashboard/user/import");
        registry.addInterceptor(templateUploadInterceptor).addPathPatterns("/dashboard/organization/import");
        registry.addInterceptor(logoUploadInterceptor).addPathPatterns("/dashboard/microserver/logo");
        registry.addInterceptor(logoUploadInterceptor).addPathPatterns("/dashboard/microapp/logo");
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> argumentResolvers) {
        argumentResolvers.add(new TokenArgumentResolver());
        argumentResolvers.add(new PageArgumentResolver());

    }

    @Override
    public void customize(ConfigurableServletWebServerFactory factory) {
        factory.addErrorPages(new ErrorPage(HttpStatus.BAD_REQUEST, "/http/400"));
        factory.addErrorPages(new ErrorPage(HttpStatus.UNAUTHORIZED, "/http/401"));
        factory.addErrorPages(new ErrorPage(HttpStatus.FORBIDDEN, "/http/403"));
        factory.addErrorPages(new ErrorPage(HttpStatus.NOT_FOUND, "/http/404"));
        factory.addErrorPages(new ErrorPage(HttpStatus.METHOD_NOT_ALLOWED, "/http/405"));
        factory.addErrorPages(new ErrorPage(HttpStatus.PAYLOAD_TOO_LARGE, "/http/413"));
        factory.addErrorPages(new ErrorPage(HttpStatus.INTERNAL_SERVER_ERROR, "/http/500"));
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {

        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowCredentials(true)
                .allowedMethods("*")
                .maxAge(3600);
    }


}