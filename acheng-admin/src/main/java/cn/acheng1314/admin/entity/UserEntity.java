//package cn.acheng1314.admin.entity;
//
//import cn.acheng1314.system.entity.SysMenu;
//import cn.acheng1314.system.entity.SysRole;
//import lombok.Data;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.core.userdetails.UserDetails;
//
//import java.util.Collection;
//import java.util.List;
//
//@Data
//public class UserEntity implements UserDetails {
//
//    // 用户id
//    private Long id;
//    // 用户名
//    private String username;
//    // 密码
//    private String password;
//    // 用户权限集合
//    private List<SysRole> userRoles;
//    // 角色菜单集合
//    private List<SysMenu> roleMenus;
//
//    @Override
//    public Collection<? extends GrantedAuthority> getAuthorities() {
//        return null;
//    }
//
//    @Override
//    public String getPassword() {
//        return null;
//    }
//
//    @Override
//    public String getUsername() {
//        return null;
//    }
//
//    @Override
//    public boolean isAccountNonExpired() {
//        return false;
//    }
//
//    @Override
//    public boolean isAccountNonLocked() {
//        return false;
//    }
//
//    @Override
//    public boolean isCredentialsNonExpired() {
//        return false;
//    }
//
//    @Override
//    public boolean isEnabled() {
//        return false;
//    }
//}
