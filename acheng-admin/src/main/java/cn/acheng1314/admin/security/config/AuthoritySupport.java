package cn.acheng1314.admin.security.config;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.admin.security.entity.JwtUser;
import cn.acheng1314.system.dto.MenuListDTO;
import cn.acheng1314.system.entity.SysMenu;
import cn.acheng1314.system.feign.SysMenuService;
import cn.acheng1314.system.vo.MenuVo;
import cn.acheng1314.system.vo.UserMenuVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
@Slf4j
public class AuthoritySupport {

    @Resource(name = "onlineUser")
    private ConcurrentHashMap<String, HttpSession> onlineUser;

    @Autowired
    private SysMenuService sysMenuService;

    /**
     * 重新加载用户的权限
     */
    public void reloadOnlineUserAuthority() {

        List<Long> userIds = onlineUser.values().stream()
                .map(session -> {
                    SecurityContext securityContext = (SecurityContext) session.getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY);
                    Authentication authentication = securityContext.getAuthentication();
                    JwtUser principal = (JwtUser) authentication.getPrincipal();
                    return principal.getId();
                })
                .collect(Collectors.toList());


        //用户权限
        ResponseWrap<List<UserMenuVO>> response = sysMenuService.listMenus(new MenuListDTO(userIds));
        List<UserMenuVO> userMenus = response.getData();

        Optional.ofNullable(userMenus).ifPresent(userMenuVOS -> {
            Map<Long, Set<SysMenu>> map = userMenuVOS.stream()
                    .collect(Collectors
                            .toMap(UserMenuVO::getUserId, UserMenuVO::getMenus, (oldKey, newKey) -> oldKey));

            onlineUser.values()
                    .forEach(session -> {
                        SecurityContext securityContext = (SecurityContext) session.getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY);
                        Authentication authentication = securityContext.getAuthentication();
                        JwtUser principal = (JwtUser) authentication.getPrincipal();

                        log.info("缓存刷新之前[{}]的权限 -> {}", principal.getUsername(), securityContext.getAuthentication().getAuthorities());

                        Optional.ofNullable(map.get(principal.getId())).ifPresent(userMenuSet ->{
                            Set<SimpleGrantedAuthority> authorities = userMenuSet
                                    .stream()
                                    .map(sysMenu -> {
                                        return new SimpleGrantedAuthority(sysMenu.getUri());
                                    })
                                    .collect(Collectors.toSet());

                            principal.setAuthorities(authorities);

                            //将缓存中的权限重置
                            UsernamePasswordAuthenticationToken result = new UsernamePasswordAuthenticationToken(
                                    principal, authentication.getCredentials(),
                                    authorities);
                            result.setDetails(authentication.getDetails());
                            securityContext.setAuthentication(result);

                            log.info("缓存刷新之后[{}]的权限 -> {}", principal.getUsername(), securityContext.getAuthentication().getAuthorities());
                        });
                    });
        });
    }

    /**
     * 获取用户权限
     *
     * @param menuVo
     * @param permissions
     * @return
     */
    public Set<GrantedAuthority> obtainPermissions(MenuVo menuVo, Set<GrantedAuthority> permissions) {
        Optional.ofNullable(menuVo).ifPresent(m -> {

            permissions.add(new SimpleGrantedAuthority(Optional.ofNullable(m.getUri()).orElseGet(() -> "")));

            //按钮
            Optional.ofNullable(m.getButtons()).ifPresent(buttons -> {
                buttons
                        .forEach(e -> permissions.add(new SimpleGrantedAuthority(e.getUri())));
            });
            //菜单
            Optional.ofNullable(m.getMenus()).ifPresent(menus -> {
                menus
                        .forEach(e -> {
                            permissions.add(new SimpleGrantedAuthority(e.getUri()));
                            obtainPermissions(e, permissions);
                        });
            });
        });
        return permissions;
    }
}
