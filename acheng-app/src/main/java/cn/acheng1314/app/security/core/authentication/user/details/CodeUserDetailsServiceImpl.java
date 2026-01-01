/**
 *
 */
package cn.acheng1314.app.security.core.authentication.user.details;

import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.RegexUtils;
import cn.acheng1314.app.security.core.pojo.UserPrincipal;
import cn.acheng1314.user.vo.LoginVO;
import cn.acheng1314.config.DefaultMessageSource;
import cn.acheng1314.user.dto.CloudManagerUserDTO;
import cn.acheng1314.user.entity.CloudManagerUser;
import cn.acheng1314.user.enums.RegisterTypeEnum;
import cn.acheng1314.user.feign.RemoteCloudManagerUserApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.social.security.SocialUserDetails;
import org.springframework.social.security.SocialUserDetailsService;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Random;

/**
 *
 * 默认的 UserDetailsService 实现
 *
 * 不做任何处理，只在控制台打印一句日志，然后抛出异常，提醒业务系统自己配置 UserDetailsService。
 *
 * @author guaniuqaq
 *
 */
@Slf4j
@Service("userDetailsService")
public class CodeUserDetailsServiceImpl implements UserDetailsService, SocialUserDetailsService {

    @Autowired
    private RemoteCloudManagerUserApi remoteCloudManagerUserApi;

    private MessageSourceAccessor messages = DefaultMessageSource.getAccessor();


    /*
     * (non-Javadoc)
     *
     * @see org.springframework.security.core.userdetails.UserDetailsService#
     * loadUserByUsername(java.lang.String)
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        log.debug("登录用户==>{}", username);
        String phone = username;
        CloudManagerUserDTO cloudManagerUserDTO = new CloudManagerUserDTO();
        if (username.contains("_")) {
            String[] codeAndMobile = username.split("_");
            phone = codeAndMobile[1];
            cloudManagerUserDTO.setCountryCode(codeAndMobile[0]);
        }

        if (!RegexUtils.isMobileExact(phone)) {
            throw new DisabledException("不正确的手机号");
        }

        cloudManagerUserDTO.setUserAccount(phone);
        cloudManagerUserDTO.setRegisterTypeEnum(RegisterTypeEnum.CODE);
        ResponseWrap<CloudManagerUser> login = remoteCloudManagerUserApi.login(cloudManagerUserDTO);
        return getSocialUserDetails(login);
    }

    @Override
    public SocialUserDetails loadUserByUserId(String userId) throws UsernameNotFoundException {

        CloudManagerUserDTO dto = new CloudManagerUserDTO();
        dto.setId(userId);
        ResponseWrap<CloudManagerUser> response = remoteCloudManagerUserApi.getById(dto);
        return getSocialUserDetails(response);
    }

    public UserDetails loadUserByWeChat(LoginVO loginVO) {
        log.debug("登录用户==>{}", loginVO);
        CloudManagerUserDTO cloudManagerUserDTO = new CloudManagerUserDTO();
        BeanUtils.copyProperties(loginVO, cloudManagerUserDTO);
        ResponseWrap<CloudManagerUser> login = remoteCloudManagerUserApi.login(cloudManagerUserDTO);
        return getSocialUserDetails(login);
    }

    private SocialUserDetails getSocialUserDetails(ResponseWrap<CloudManagerUser> response) {
        CloudManagerUser user = response.getData();
        if (null == user){
            throw new DisabledException("用户信息获取失败");
        }

        return new UserPrincipal(user.getId(), user.getUserAccount(), user.getUsername(), user.getPassword(), AuthorityUtils.commaSeparatedStringToAuthorityList("ROLE_APP_USER"));
    }

}
