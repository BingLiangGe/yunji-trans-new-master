package cn.acheng1314.user.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@AllArgsConstructor
@Builder
@Data
public class CloudManagerWeChatVO {

    private String userAccount;

    private String username;

    private String refreshToken;

    private String openId;

    public CloudManagerWeChatVO() {
    }
}
