package com.yunji.dto;

import lombok.Data;

@Data
public class SmsDto {
    private String phone;

    private String code;

    private Integer smsType;//1注册、2登录、3、修改密码、4、更换手机号

    private String bodySign;

    private String msg;

    private String template;

}
