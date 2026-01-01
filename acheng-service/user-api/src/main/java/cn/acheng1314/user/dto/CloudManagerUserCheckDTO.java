package cn.acheng1314.user.dto;

import lombok.Data;

/**
 * 验证码DTO
 */
@Data
public class CloudManagerUserCheckDTO {

    private String userAccount;

    private String code;

    //短信验证码类型//1注册、2登录、3、修改密码、4、更换手机号 5 重置密码
    private Integer type;

    //安全码
    private String securityCode;
}
