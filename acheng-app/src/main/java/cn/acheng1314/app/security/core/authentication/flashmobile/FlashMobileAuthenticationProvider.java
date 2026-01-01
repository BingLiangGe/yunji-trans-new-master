package cn.acheng1314.app.security.core.authentication.flashmobile;

import cn.acheng1314.app.security.core.authentication.user.details.CodeUserDetailsServiceImpl;
import cn.acheng1314.user.enums.RegisterTypeEnum;
import cn.acheng1314.user.vo.LoginVO;
import cn.acheng1314.flashmobile.config.FlashMobileConfig;
import cn.acheng1314.flashmobile.model.FlashMobileRequest;
import cn.acheng1314.flashmobile.model.FlashMobileResponse;
import cn.acheng1314.flashmobile.server.FlashMobileServer;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;

public class FlashMobileAuthenticationProvider implements AuthenticationProvider {

    private CodeUserDetailsServiceImpl userDetailsService;

    private FlashMobileConfig flashMobileConfig;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        FlashMobileAuthenticationToken authenticationToken = (FlashMobileAuthenticationToken) authentication;
        LoginVO loginVO = (LoginVO) authenticationToken.getPrincipal();
        String flashToken = loginVO.getMobileToken();
        FlashMobileRequest flashMobileRequest = new FlashMobileRequest();
        flashMobileRequest.setToken(flashToken);
        flashMobileRequest.setFlashLoginUrl(flashMobileConfig.getFlashLoginUrl());
        flashMobileRequest.setAppKey(flashMobileConfig.getAppKey());
        flashMobileRequest.setAppId(flashMobileConfig.getAppId());
        FlashMobileResponse response = FlashMobileServer.check(flashMobileRequest);
        if (!response.getSuccess()){
            throw new InternalAuthenticationServiceException(response.getMessage());
        }

        //闪验没有区号返回，暂时写死86
        loginVO.setUserAccount(response.getMobile());
        loginVO.setCountryCode("86");
        loginVO.setRegisterTypeEnum(RegisterTypeEnum.CODE);
        UserDetails user = userDetailsService.loadUserByWeChat(loginVO);

        if (user == null) {
            throw new InternalAuthenticationServiceException("无法获取用户信息");
        }

        FlashMobileAuthenticationToken authenticationResult = new FlashMobileAuthenticationToken(user.getAuthorities(), user);

        authenticationResult.setDetails(authenticationToken.getDetails());

        return authenticationResult;
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return FlashMobileAuthenticationToken.class.isAssignableFrom(authentication);
    }

    public void setUserDetailsService(CodeUserDetailsServiceImpl userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    public void setFlashMobileConfig(FlashMobileConfig config){
        this.flashMobileConfig = config;
    }
}
