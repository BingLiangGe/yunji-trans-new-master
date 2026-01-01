package cn.acheng1314.user.dto;

import lombok.Data;

@Data
public class WeChatTokenDTO {

    private String userId;

    private String accessToken;

    private String refreshToken;

    private Integer expiresIn;
}
