package cn.acheng1314.user.dto;

import cn.acheng1314.user.enums.RegisterTypeEnum;
import lombok.Data;

@Data
public class CloudManagerUserDTO {

    private String id;

    private String userAccount;

    private String password;

    private RegisterTypeEnum registerTypeEnum;

    private String countryCode;

    //openid
    private String openid;

    //微信昵称
    private String nickname;

    //性别 普通用户性别，1 为男性，2 为女性
    private Integer sex;

    //省
    private String province;

    //市
    private String city;

    //国家
    private String country;

    //用户头像
    private String headImgUrl;

    //json数组，特殊字段
    private String privilege;

    //用户统一标识。针对一个微信开放平台帐号下的应用，同一用户的 unionid 是唯一的。
    private String unionId;

    private String accessToken;

    private String refreshToken;

    //过期时间
    private Integer expiresIn;
}
