package cn.acheng1314.admin.security.service.impl;

import acheng1314.cn.exceptions.ForbiddenException;
import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.admin.security.config.AuthoritySupport;
import cn.acheng1314.admin.security.entity.JwtUser;
import cn.acheng1314.config.DefaultMessageSource;
import cn.acheng1314.system.dto.AdminIdDTO;
import cn.acheng1314.system.dto.AdminUserQueryOneDTO;
import cn.acheng1314.system.entity.SysAdminUser;
import cn.acheng1314.system.feign.RemoteSysAdminUserService;
import cn.acheng1314.system.feign.SysMenuService;
import cn.acheng1314.system.vo.MenuVo;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

/**
 *
 */
@Service
@Slf4j
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private RemoteSysAdminUserService remoteSysAdminUserService;

    @Autowired
    private SysMenuService sysMenuService;

    @Autowired
    private AuthoritySupport authoritySupport;

    private MessageSourceAccessor messages = DefaultMessageSource.getAccessor();

    @SneakyThrows
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("登录用户==>{}", username);
        AdminUserQueryOneDTO adminUserQueryOneDTO = new AdminUserQueryOneDTO();
        adminUserQueryOneDTO.setUsername(username);
        ResponseWrap<SysAdminUser> response = remoteSysAdminUserService.getAdminUserByUserName(adminUserQueryOneDTO);
        SysAdminUser sysAdminUser = response.getData();
        if (sysAdminUser == null) {
            throw new NotFoundException("用户不存在");
        }

        if (!sysAdminUser.getEnabled()) {
            throw new ForbiddenException("该用户已被禁用,请联系管理员!");
        }

        //查询用户权限
        ResponseWrap<MenuVo> menuVoResponse = sysMenuService.getMenuByAdmin(new AdminIdDTO(sysAdminUser.getId()));
        MenuVo menuVo = menuVoResponse.getData();

        Set<GrantedAuthority> authorities = new HashSet<>();
        authorities = authoritySupport.obtainPermissions(menuVo, authorities);

        return new JwtUser(sysAdminUser, authorities);
    }

}
