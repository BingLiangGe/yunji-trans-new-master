package cn.acheng1314.admin.aspect;

import cn.acheng1314.admin.security.config.AuthoritySupport;
import lombok.extern.slf4j.Slf4j;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Aspect
@Slf4j
@Component
public class SecurityAdvice {

    @Autowired
    private AuthoritySupport authoritySupport;


    @AfterReturning(value = "@annotation(cn.acheng1314.admin.annotation.RefreshAuthority)")
    public void refreshAuthority(JoinPoint point) {
        log.info("方法[{}]执行,用户权限刷新中...", point.getSignature().getName());
        authoritySupport.reloadOnlineUserAuthority();
    }

}
