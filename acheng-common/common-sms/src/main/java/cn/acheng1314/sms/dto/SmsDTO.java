package cn.acheng1314.sms.dto;

import lombok.Data;

import java.io.Serializable;

/**
 *
 */
@Data
public class SmsDTO implements Serializable {

    /**
     * 手机号
     */
    private String mobile;


    /**
     * 短信息类型1注册、2登录、3、修改密码、4、更换手机号5公共通用短信
     */
    private Integer smsType;

    /**
     * 签名
     */
    private String codeSign;
}
