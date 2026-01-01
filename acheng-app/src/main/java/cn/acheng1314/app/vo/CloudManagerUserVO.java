package cn.acheng1314.app.vo;

import cn.acheng1314.user.entity.CloudManagerUser;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CloudManagerUserVO {

    private String username;

    private String userAccount;

    private String weChatName;

    private String headImgUrl;

    private String countryCode;

    private String openId;

//    //0:无 1：有
//    private int hasVip;
//
//    //过期时间
//    private LocalDateTime expireTime;

    public CloudManagerUserVO(CloudManagerUser cloudManagerUser) {
        this.username = cloudManagerUser.getUsername();
        this.userAccount = cloudManagerUser.getUserAccount();
        this.weChatName = cloudManagerUser.getWechatName();
        this.headImgUrl = cloudManagerUser.getHeadImgUrl();
        this.countryCode = cloudManagerUser.getCountryCode();
        this.openId = cloudManagerUser.getOpenId();
    }
}
