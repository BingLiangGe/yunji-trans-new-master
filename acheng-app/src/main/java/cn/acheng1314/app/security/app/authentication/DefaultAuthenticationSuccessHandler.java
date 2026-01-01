package cn.acheng1314.app.security.app.authentication;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.app.security.core.pojo.UserPrincipal;
import cn.acheng1314.app.security.core.pojo.YunJiOAuthAccessToken;
import cn.acheng1314.app.security.core.properties.OAuth2ClientProperties;
import cn.acheng1314.app.security.core.properties.SecurityProperties;
import cn.acheng1314.device.dto.CloudManagerDeviceQueryDTO;
import cn.acheng1314.device.dto.DoDeviceTypeDTO;
import cn.acheng1314.device.entity.CloudManagerDeviceMatch;
import cn.acheng1314.device.entity.DeviceType;
import cn.acheng1314.device.feign.RemoteCloudManagerDeviceApi;
import cn.acheng1314.device.feign.RemoteDeviceTypeApi;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.codec.Base64;
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.security.oauth2.common.exceptions.UnapprovedClientAuthenticationException;
import org.springframework.security.oauth2.provider.*;
import org.springframework.security.oauth2.provider.token.AuthorizationServerTokenServices;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * APP环境下认证成功处理器
 *
 * @author guaniuqaq
 */
@Component("defaultAuthenticationSuccessHandler")
@Slf4j
public class DefaultAuthenticationSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ClientDetailsService clientDetailsService;

    @Autowired
    private AuthorizationServerTokenServices authorizationServerTokenServices;

    @Autowired
    private RemoteCloudManagerDeviceApi remoteCloudManagerDeviceApi;

    @Autowired
    private RemoteDeviceTypeApi remoteDeviceTypeApi;

    @Autowired
    private SecurityProperties securityProperties;

    /*
     * (non-Javadoc)
     *
     * @see org.springframework.security.web.authentication.
     * AuthenticationSuccessHandler#onAuthenticationSuccess(javax.servlet.http.
     * HttpServletRequest, javax.servlet.http.HttpServletResponse,
     * org.springframework.security.core.Authentication)
     */
    @SuppressWarnings("unchecked")
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        //客户端自行处理auth认证
        OAuth2ClientProperties client = securityProperties.getOauth2().getClients()[0];
        String clientId = client.getClientId();

        ClientDetails clientDetails = clientDetailsService.loadClientByClientId(clientId);

        if (clientDetails == null) {
            throw new UnapprovedClientAuthenticationException("clientId对应的配置信息不存在:" + clientId);
        }
        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
//        String jwtToken = JwtTokenUtils.createToken(principal.getUsername(),"APP",true);
//        redisUtil.set(AppConstants.USER_TOKEN_PREFIX + AppConstants.OAUTH_PREFIX + principal.getUsername(), jwtToken,
//                AdminConstants.JWT_TTL, TimeUnit.MILLISECONDS);

        TokenRequest tokenRequest = new TokenRequest(MapUtils.EMPTY_MAP, clientId, clientDetails.getScope(), "custom");

        OAuth2Request oAuth2Request = tokenRequest.createOAuth2Request(clientDetails);

        OAuth2Authentication oAuth2Authentication = new OAuth2Authentication(oAuth2Request, authentication);

        //自定义返回格式
        OAuth2AccessToken accessToken = authorizationServerTokenServices.createAccessToken(oAuth2Authentication);
        YunJiOAuthAccessToken token = new YunJiOAuthAccessToken();
        token.setToken(accessToken.getValue());
        token.setUserAccount(principal.getMobile());

        //查询用户的默认设备
        CloudManagerDeviceQueryDTO cloudManagerDeviceQueryDTO = new CloudManagerDeviceQueryDTO();
        cloudManagerDeviceQueryDTO.setUserAccount(principal.getMobile());
        CloudManagerDeviceMatch cloudManagerDeviceMatch = remoteCloudManagerDeviceApi.queryDefault(cloudManagerDeviceQueryDTO).getData();

        //给予默认设备
        if (null != cloudManagerDeviceMatch) {
            token.setDefaultDevice(cloudManagerDeviceMatch.getDeviceTag());
            ResponseWrap<DeviceType> deviceTypeByTag = remoteDeviceTypeApi.getDeviceTypeByTag(DoDeviceTypeDTO.builder().deviceTag(cloudManagerDeviceMatch.getDeviceTag()).build());
            if (Objects.equals(deviceTypeByTag.getCode(), HttpStatus.OK.value())) {
                DeviceType deviceType = deviceTypeByTag.getData();
                token.setDeviceTypeName(deviceType.getName());
                token.setDeviceImgUrl(deviceType.getImgUrl());
                token.setDeviceTypeCode(deviceType.getCode());
            }
        }


        //如果用户没有密码，给予前端一个标示强制初始化密码
        if (StringUtils.isNotBlank(principal.getPassword())) {
            token.setHasPassword(true);
        }

        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(ResponseWrap.instance().wrap(token, "登录成功")));

    }

    private String[] extractAndDecodeHeader(String header, HttpServletRequest request) throws IOException {

        byte[] base64Token = header.substring(6).getBytes(StandardCharsets.UTF_8);
        byte[] decoded;
        try {
            decoded = Base64.decode(base64Token);
        } catch (IllegalArgumentException e) {
            throw new BadCredentialsException("Failed to decode basic authentication token");
        }

        String token = new String(decoded, StandardCharsets.UTF_8);

        int delim = token.indexOf(":");

        if (delim == -1) {
            throw new BadCredentialsException("Invalid basic authentication token");
        }
        return new String[]{token.substring(0, delim), token.substring(delim + 1)};
    }

}
