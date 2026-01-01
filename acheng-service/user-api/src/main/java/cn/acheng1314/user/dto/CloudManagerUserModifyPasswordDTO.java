package cn.acheng1314.user.dto;

import lombok.Data;

@Data
public class CloudManagerUserModifyPasswordDTO {

    private String userAccount;

    private String oldPassword;

    private String password;

    //短信验证码类型//1注册、2登录、3、修改密码、4、更换手机号 5 重置密码
    private Integer type;

    private String code;

    private String securityCode;

    private String channelId;
}
