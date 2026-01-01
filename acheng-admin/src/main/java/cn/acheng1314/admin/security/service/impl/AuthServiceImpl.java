/**
 *
 */
package cn.acheng1314.admin.security.service.impl;

import cn.acheng1314.admin.security.entity.JwtUser;
import cn.acheng1314.admin.security.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;

import javax.servlet.http.HttpServletRequest;
import java.net.URL;
import java.util.Set;


@Component("authService")
@Slf4j
public class AuthServiceImpl implements AuthService {

    private AntPathMatcher antPathMatcher = new AntPathMatcher();

    @Override
    public boolean hasPermission(HttpServletRequest request, Authentication authentication) {
        Object principal = authentication.getPrincipal();
        String requestURI = request.getRequestURI();

        boolean hasPermission = false;

        if (principal instanceof JwtUser) {
            Set<GrantedAuthority> grantedAuthorities = (Set<GrantedAuthority>) ((JwtUser) principal).getAuthorities();
            hasPermission = grantedAuthorities.stream()
                    .map(GrantedAuthority::getAuthority)
                    .anyMatch(permission -> antPathMatcher.match(permission, requestURI));
        }

        if (!hasPermission) {
            log.info("用户[{}]无权限访问接口[{}]!", ((JwtUser) authentication.getPrincipal()).getUsername(), requestURI);
        }

        return hasPermission;
    }

}
