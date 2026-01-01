package cn.acheng1314.app.security.core.authentication.password;

import acheng1314.cn.exceptions.AuthException;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.app.security.core.authentication.user.details.PasswordUserDetailsServiceImpl;
import cn.acheng1314.app.security.core.pojo.UserPrincipal;
import cn.acheng1314.user.dto.CloudManagerUserDTO;
import cn.acheng1314.user.entity.CloudManagerUser;
import cn.acheng1314.user.enums.RegisterTypeEnum;
import com.netflix.hystrix.exception.HystrixRuntimeException;
import lombok.SneakyThrows;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.AbstractUserDetailsAuthenticationProvider;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Objects;

/**
 * 自定义密码校验
 */
public class PasswordAuthenticationProvider extends AbstractUserDetailsAuthenticationProvider {

    private PasswordUserDetailsServiceImpl userDetailsService;

    @Override
    protected void additionalAuthenticationChecks(UserDetails userDetails, UsernamePasswordAuthenticationToken authentication) throws AuthenticationException {
        UserPrincipal userPrincipal = (UserPrincipal) userDetails;
        CloudManagerUserDTO cloudManagerUserDTO = new CloudManagerUserDTO();
        cloudManagerUserDTO.setRegisterTypeEnum(RegisterTypeEnum.PASSWORD);
        cloudManagerUserDTO.setUserAccount(userPrincipal.getMobile());
        cloudManagerUserDTO.setPassword(authentication.getCredentials().toString());
        ResponseWrap<CloudManagerUser> login =
                userDetailsService.login(cloudManagerUserDTO);
        if (!Objects.equals(login.getCode(), 200)) {
            throw new InternalAuthenticationServiceException(login.getMsg());
        }
    }

    @Override
    protected UserDetails retrieveUser(String username, UsernamePasswordAuthenticationToken authentication) throws AuthenticationException {
        UserDetails loadedUser;
        loadedUser = this.getUserDetailsService().loadUserByUsername(username);
        if (loadedUser == null) {
            throw new InternalAuthenticationServiceException("账号或密码错误");
        }
        return loadedUser;
    }

    public PasswordUserDetailsServiceImpl getUserDetailsService() {
        return userDetailsService;
    }


    public void setUserDetailsService(PasswordUserDetailsServiceImpl userDetailsService) {
        this.userDetailsService = userDetailsService;
    }


}
