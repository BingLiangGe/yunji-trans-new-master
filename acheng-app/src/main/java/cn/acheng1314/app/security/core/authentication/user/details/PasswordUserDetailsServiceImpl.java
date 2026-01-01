package cn.acheng1314.app.security.core.authentication.user.details;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.app.security.core.pojo.UserPrincipal;
import cn.acheng1314.user.dto.CloudManagerUserDTO;
import cn.acheng1314.user.entity.CloudManagerUser;
import cn.acheng1314.user.feign.RemoteCloudManagerUserApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service("passwordUserDetailsService")
public class PasswordUserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private RemoteCloudManagerUserApi remoteCloudManagerUserApi;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        CloudManagerUserDTO cloudManagerUserDTO = new CloudManagerUserDTO();
        cloudManagerUserDTO.setUserAccount(username);
        ResponseWrap<CloudManagerUser> responseWrap = remoteCloudManagerUserApi.getByUserAccount(cloudManagerUserDTO);
        if (!Objects.equals(responseWrap.getCode(), 200)){
            throw new InternalAuthenticationServiceException(responseWrap.getMsg());
        }
        CloudManagerUser cloudManagerUser = responseWrap.getData();
        return new UserPrincipal(cloudManagerUser.getId(), cloudManagerUser.getUserAccount(), cloudManagerUser.getUsername(), cloudManagerUser.getPassword(), AuthorityUtils.commaSeparatedStringToAuthorityList("ROLE_APP_USER"));
    }

    public ResponseWrap<CloudManagerUser> login(CloudManagerUserDTO dto){
        return remoteCloudManagerUserApi.login(dto);
    }
}
