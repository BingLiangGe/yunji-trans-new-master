package cn.acheng1314.app.security.core.pojo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.security.oauth2.common.DefaultOAuth2AccessToken;
import org.springframework.security.oauth2.common.OAuth2AccessToken;

@Data
public class YunJiOAuthAccessToken {

    private boolean hasPassword;

    private String token;

    private String defaultDevice;

    private String deviceImgUrl;

    private String deviceTypeName;

    private String deviceTypeCode;

    private String userAccount;

}
