package cn.acheng1314.app.vo;

import lombok.Data;

@Data
public class WeChatRefreshResponse {

    private String openId;

    private String accessToken;

    private String refreshToken;

    private Integer expiresIn;
}
